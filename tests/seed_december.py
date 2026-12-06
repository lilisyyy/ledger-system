# -*- coding: utf-8 -*-
"""补齐 demo2026 账号 2026-12 的演示凭证（先删残留再重建）。"""
import json
import urllib.request
import urllib.error

BASE = "http://localhost:8099"
_token = None


def req(method, path, body=None):
    headers = {"Content-Type": "application/json"}
    if _token:
        headers["Authorization"] = "Bearer " + _token
    data = json.dumps(body).encode("utf-8") if body is not None else None
    r = urllib.request.Request(BASE + path, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(r, timeout=20) as resp:
            text = resp.read().decode("utf-8")
    except urllib.error.HTTPError as e:
        text = e.read().decode("utf-8")
    d = json.loads(text)
    if d.get("code") != 200:
        raise RuntimeError("%s %s -> %s" % (method, path, text))
    return d.get("data")


def entry(acc_id, direction, amount, summary):
    return {"accountId": acc_id, "direction": direction, "amount": amount, "summary": summary}


def main():
    global _token
    login = req("POST", "/api/auth/login", {"username": "demo2026", "password": "Demo@2026"})
    _token = login["token"]

    accounts = req("GET", "/api/accounts")
    A = {a["name"]: a["id"] for a in accounts}

    # 删除 12 月残留凭证
    old = req("GET", "/api/vouchers?start=2026-12-01&end=2026-12-31&size=100")
    for v in old["records"]:
        req("DELETE", "/api/vouchers/%s" % v["id"])
    print("已清理 %d 张 12 月残留凭证" % old["total"])

    salary, food, traffic, shop, transfer = 13000, 1520, 410, 760, 300
    vouchers = [
        ("2026-12-05", "12月工资", [
            entry(A["银行卡"], "DEBIT", salary, "工资入账"),
            entry(A["工资收入"], "CREDIT", salary, "工资入账"),
        ]),
        ("2026-12-10", "12月餐饮", [
            entry(A["餐饮支出"], "DEBIT", round(food * 0.6, 2), "日常用餐"),
            entry(A["银行卡"], "CREDIT", round(food * 0.6, 2), "日常用餐"),
        ]),
        ("2026-12-18", "12月聚餐", [
            entry(A["餐饮支出"], "DEBIT", round(food * 0.4, 2), "朋友聚餐"),
            entry(A["微信钱包"], "CREDIT", round(food * 0.4, 2), "朋友聚餐"),
        ]),
        ("2026-12-15", "12月交通", [
            entry(A["交通支出"], "DEBIT", traffic, "通勤打车"),
            entry(A["支付宝"], "CREDIT", traffic, "通勤打车"),
        ]),
        ("2026-12-20", "12月购物", [
            entry(A["购物支出"], "DEBIT", shop, "网购"),
            entry(A["银行卡"], "CREDIT", shop, "网购"),
        ]),
        ("2026-12-25", "12月转账", [
            entry(A["支付宝"], "DEBIT", transfer, "银行卡转支付宝"),
            entry(A["银行卡"], "CREDIT", transfer, "银行卡转支付宝"),
        ]),
    ]
    for date, remark, entries in vouchers:
        req("POST", "/api/vouchers", {"voucherDate": date, "remark": remark, "entries": entries})
    print("已写入 %d 张 12 月凭证" % len(vouchers))

    trend = req("GET", "/api/analysis/trend")["data"]
    print("===== 验证趋势 =====")
    for t in trend:
        print(t["month"], "收入", str(t["income"]), "支出", str(t["expense"]))


if __name__ == "__main__":
    main()

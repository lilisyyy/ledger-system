# -*- coding: utf-8 -*-
"""重建 testcsq01 的单月标准测试数据（4 张凭证，对应测试指南的标准预期值）。"""
import json
import urllib.request
import urllib.error

BASE = "http://localhost:8099"
USERNAME = "testcsq01"
PASSWORD = "".join(map(chr, [49, 50, 51, 52, 53, 54]))
NICKNAME = "测试账号"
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
    try:
        req("POST", "/api/auth/register",
            {"username": USERNAME, "password": PASSWORD, "nickname": NICKNAME})
        print("账号已注册")
    except RuntimeError as e:
        if "已存在" not in str(e):
            raise
        print("账号已存在，直接登录")

    _token = req("POST", "/api/auth/login",
                 {"username": USERNAME, "password": PASSWORD})["token"]

    accounts = {a["name"]: a["id"] for a in req("GET", "/api/accounts")}
    for name in ["必需", "报销"]:
        req("POST", "/api/tags", {"name": name})
    for name, typ in [("餐饮支出", "EXPENSE"), ("交通支出", "EXPENSE"), ("工资收入", "INCOME")]:
        req("POST", "/api/categories", {"name": name, "type": typ, "enabled": True})
    cats = {c["name"]: c["id"] for c in req("GET", "/api/categories")}
    req("POST", "/api/budgets",
        {"categoryId": cats["餐饮支出"], "month": "2026-12", "amount": 200})

    vouchers = [
        ("2026-12-01", "工资", [
            entry(accounts["银行卡"], "DEBIT", 5000, "工资入账"),
            entry(accounts["工资收入"], "CREDIT", 5000, "工资入账"),
        ]),
        ("2026-12-01", "午餐", [
            entry(accounts["餐饮支出"], "DEBIT", 68, "午餐"),
            entry(accounts["现金"], "CREDIT", 68, "午餐"),
        ]),
        ("2026-12-01", "打车", [
            entry(accounts["交通支出"], "DEBIT", 32, "打车"),
            entry(accounts["现金"], "CREDIT", 32, "打车"),
        ]),
        ("2026-12-01", "转账", [
            entry(accounts["支付宝"], "DEBIT", 1000, "银行卡转支付宝"),
            entry(accounts["银行卡"], "CREDIT", 1000, "银行卡转支付宝"),
        ]),
    ]
    for date, remark, entries in vouchers:
        req("POST", "/api/vouchers", {"voucherDate": date, "remark": remark, "entries": entries})
    print("已写入 %d 张凭证" % len(vouchers))

    ov = req("GET", "/api/analysis/overview")
    assets = req("GET", "/api/analysis/assets")
    total = req("GET", "/api/vouchers?size=1")["total"]
    print("===== 验证 =====")
    print("总览:", ov)
    print("资产负债:", assets)
    print("凭证数:", total)


if __name__ == "__main__":
    main()

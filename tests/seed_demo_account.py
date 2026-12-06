# -*- coding: utf-8 -*-
"""新建一个含 6 个月数据的演示账号，用于答辩演示（2026-07 ~ 2026-12）。"""
import json
import urllib.request
import urllib.error

BASE = "http://localhost:8099"
USERNAME = "demo2026"
PASSWORD = "Demo@2026"
NICKNAME = "演示账号"

_token = None


def req(method, path, body=None, raw=False):
    url = BASE + path
    headers = {"Content-Type": "application/json"}
    if _token:
        headers["Authorization"] = "Bearer " + _token
    data = json.dumps(body).encode("utf-8") if body is not None else None
    r = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(r, timeout=20) as resp:
            text = resp.read().decode("utf-8")
    except urllib.error.HTTPError as e:
        text = e.read().decode("utf-8")
    if raw:
        return text
    d = json.loads(text)
    if d.get("code") != 200:
        raise RuntimeError("%s %s -> %s" % (method, path, text))
    return d.get("data")


def fid(accounts, name):
    for a in accounts:
        if a["name"] == name:
            return a["id"]
    raise RuntimeError("找不到科目：" + name)


def voucher(date, remark, entries, tag_ids=None):
    body = {"voucherDate": date, "remark": remark, "entries": entries}
    if tag_ids:
        body["tagIds"] = tag_ids
    req("POST", "/api/vouchers", body)


def entry(acc_id, direction, amount, summary):
    return {"accountId": acc_id, "direction": direction, "amount": amount, "summary": summary}


def main():
    global _token

    # 1. 注册（若已存在则登录）
    try:
        req("POST", "/api/auth/register",
            {"username": USERNAME, "password": PASSWORD, "nickname": NICKNAME})
        print("账号已注册")
    except RuntimeError as e:
        if "已存在" not in str(e):
            raise
        print("账号已存在，直接登录")

    login = req("POST", "/api/auth/login", {"username": USERNAME, "password": PASSWORD})
    _token = login["token"]
    print("登录成功，token 长度", len(_token))

    # 2. 预置科目
    accounts = req("GET", "/api/accounts")
    A = {n: fid(accounts, n) for n in
         ["现金", "银行卡", "微信钱包", "支付宝", "花呗", "信用卡", "净资产",
          "工资收入", "红包收入", "兼职收入", "餐饮支出", "交通支出", "购物支出"]}

    # 3. 标签
    tags = {}
    for name in ["日常", "固定支出", "可报销", "娱乐"]:
        tags[name] = req("POST", "/api/tags", {"name": name})
    print("标签已创建:", tags)

    # 4. 分类（预算要用分类 ID）
    for name, typ in [("餐饮支出", "EXPENSE"), ("交通支出", "EXPENSE"),
                      ("购物支出", "EXPENSE"), ("工资收入", "INCOME"),
                      ("兼职收入", "INCOME")]:
        req("POST", "/api/categories", {"name": name, "type": typ, "enabled": True})
    cats = req("GET", "/api/categories")
    C = {}
    for c in cats:
        C[c["name"]] = c["id"]
    print("分类:", C)

    # 5. 六个月数据：金额逐月变化，趋势图有起伏
    months = [
        ("2026-07", 12000, 1680, 520, 980,  320),
        ("2026-08", 12000, 1920, 640, 1560, 400),
        ("2026-09", 12500, 1750, 480, 820,  260),
        ("2026-10", 12500, 2240, 880, 2100, 500),
        ("2026-11", 13000, 1980, 560, 1180, 380),
        ("2026-12", 13000, 1520, 410, 760,  300),
    ]
    count = 0
    for month, salary, food, traffic, shop, transfer in months:
        d1 = month + "-05"
        d2 = month + "-10"
        d3 = month + "-15"
        d4 = month + "-20"
        d5 = month + "-25"
        # 工资
        voucher(d1, month + " 工资", [
            entry(A["银行卡"], "DEBIT", salary, "工资入账"),
            entry(A["工资收入"], "CREDIT", salary, "工资入账"),
        ], [tags["固定支出"]])
        # 餐饮（分两笔）
        voucher(d2, month + " 餐饮", [
            entry(A["餐饮支出"], "DEBIT", round(food * 0.6, 2), "日常用餐"),
            entry(A["银行卡"], "CREDIT", round(food * 0.6, 2), "日常用餐"),
        ], [tags["日常"]])
        voucher(month + "-18", month + " 聚餐", [
            entry(A["餐饮支出"], "DEBIT", round(food * 0.4, 2), "朋友聚餐"),
            entry(A["微信钱包"], "CREDIT", round(food * 0.4, 2), "朋友聚餐"),
        ], [tags["娱乐"]])
        # 交通
        voucher(d3, month + " 交通", [
            entry(A["交通支出"], "DEBIT", traffic, "通勤打车"),
            entry(A["支付宝"], "CREDIT", traffic, "通勤打车"),
        ], [tags["日常"]])
        # 购物
        voucher(d4, month + " 购物", [
            entry(A["购物支出"], "DEBIT", shop, "网购"),
            entry(A["银行卡"], "CREDIT", shop, "网购"),
        ], [tags["可报销"]])
        # 转账到支付宝
        voucher(d5, month + " 转账", [
            entry(A["支付宝"], "DEBIT", transfer, "银行卡转支付宝"),
            entry(A["银行卡"], "CREDIT", transfer, "银行卡转支付宝"),
        ])
        # 预算
        req("POST", "/api/budgets",
            {"categoryId": C.get("餐饮支出"), "month": month, "amount": 2000})
        req("POST", "/api/budgets",
            {"categoryId": C.get("购物支出"), "month": month, "amount": 1500})
        count += 6
    print("已写入 %d 张凭证" % count)

    # 6. 验证
    ov = req("GET", "/api/analysis/overview")
    trend = req("GET", "/api/analysis/trend")["data"]
    assets = req("GET", "/api/analysis/assets")
    pie = req("GET", "/api/analysis/expense-pie")["data"]
    print("===== 验证 =====")
    print("总览:", ov)
    print("趋势:", [(t["month"], str(t["income"]), str(t["expense"])) for t in trend])
    print("资产负债:", assets)
    print("支出饼图:", [(p["name"], str(p["value"])) for p in pie])
    print("账号 %s / %s" % (USERNAME, PASSWORD))


if __name__ == "__main__":
    main()

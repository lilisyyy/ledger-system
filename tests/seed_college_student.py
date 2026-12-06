# -*- coding: utf-8 -*-
"""给 test01 灌入 2026-09~12 的大学生消费数据（可重复执行，会先清理旧数据）。"""
import json
import urllib.request
import urllib.error

BASE = "http://localhost:8099"
USERNAME = "test01"
PASSWORD = "".join(map(chr, [49, 50, 51, 52, 53, 54]))
_token = None


def req(method, path, body=None):
    headers = {"Content-Type": "application/json"}
    if _token:
        headers["Authorization"] = "Bearer " + _token
    data = json.dumps(body, ensure_ascii=False).encode("utf-8") if body is not None else None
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


def e(name, direction, amount, summary):
    return {"accountId": ACCOUNTS[name], "direction": direction, "amount": amount, "summary": summary}


def ensure(getter, name, payload, creator):
    """按名称查找，不存在则创建后重新拉取列表；不依赖创建接口的返回结构。"""
    items = getter()
    item = next((x for x in items if x["name"] == name), None)
    if item is None:
        creator(payload)
        items = getter()
        item = next((x for x in items if x["name"] == name), None)
    if item is None:
        raise RuntimeError("创建失败：" + name)
    return item


# 2026-09 ~ 2026-12，一学期：住宿一次性支出 + 家长按月打生活费 + 餐饮为主、学习资料为辅的大学生日常
PLAN = [
    ("2026-09", [
        ("09-01", "家长资助住宿", [("银行卡", "DEBIT", 1200, "家庭资助"), ("生活费收入", "CREDIT", 1200, "家庭资助")], "固定支出"),
        ("09-01", "秋季生活费", [("微信钱包", "DEBIT", 1800, "生活费"), ("生活费收入", "CREDIT", 1800, "生活费")], "固定支出"),
        ("09-03", "住宿费", [("住宿支出", "DEBIT", 1200, "住宿费"), ("银行卡", "CREDIT", 1200, "住宿费")], "固定支出"),
        ("09-05", "教材资料", [("学习支出", "DEBIT", 320, "教材"), ("支付宝", "CREDIT", 320, "教材")], "学习"),
        ("09-10", "食堂餐饮", [("餐饮支出", "DEBIT", 620, "食堂"), ("微信钱包", "CREDIT", 620, "食堂")], "日常"),
        ("09-18", "外卖聚餐", [("餐饮支出", "DEBIT", 260, "外卖"), ("微信钱包", "CREDIT", 260, "外卖")], "日常"),
        ("09-15", "公交地铁", [("交通支出", "DEBIT", 120, "通勤"), ("支付宝", "CREDIT", 120, "通勤")], "日常"),
        ("09-20", "日用购物", [("购物支出", "DEBIT", 280, "日用品"), ("支付宝", "CREDIT", 280, "日用品")], "日常"),
        ("09-25", "电影娱乐", [("娱乐支出", "DEBIT", 150, "电影"), ("微信钱包", "CREDIT", 150, "电影")], "日常"),
        ("09-28", "校内兼职", [("支付宝", "DEBIT", 400, "兼职"), ("兼职收入", "CREDIT", 400, "兼职")], "兼职"),
    ]),
    ("2026-10", [
        ("10-01", "10月生活费", [("微信钱包", "DEBIT", 1800, "生活费"), ("生活费收入", "CREDIT", 1800, "生活费")], "固定支出"),
        ("10-05", "食堂餐饮", [("餐饮支出", "DEBIT", 650, "食堂"), ("微信钱包", "CREDIT", 650, "食堂")], "日常"),
        ("10-18", "外卖聚餐", [("餐饮支出", "DEBIT", 280, "聚餐"), ("微信钱包", "CREDIT", 280, "聚餐")], "日常"),
        ("10-12", "打印资料", [("学习支出", "DEBIT", 120, "打印复印"), ("支付宝", "CREDIT", 120, "打印复印")], "学习"),
        ("10-15", "交通出行", [("交通支出", "DEBIT", 100, "通勤"), ("支付宝", "CREDIT", 100, "通勤")], "日常"),
        ("10-20", "换季购物", [("购物支出", "DEBIT", 300, "衣物"), ("支付宝", "CREDIT", 300, "衣物")], "日常"),
        ("10-22", "话费充值", [("通讯支出", "DEBIT", 60, "话费"), ("微信钱包", "CREDIT", 60, "话费")], "固定支出"),
        ("10-25", "周末娱乐", [("娱乐支出", "DEBIT", 180, "娱乐"), ("微信钱包", "CREDIT", 180, "娱乐")], "日常"),
        ("10-28", "兼职收入", [("支付宝", "DEBIT", 500, "兼职"), ("兼职收入", "CREDIT", 500, "兼职")], "兼职"),
    ]),
    ("2026-11", [
        ("11-01", "11月生活费", [("微信钱包", "DEBIT", 1800, "生活费"), ("生活费收入", "CREDIT", 1800, "生活费")], "固定支出"),
        ("11-06", "食堂餐饮", [("餐饮支出", "DEBIT", 640, "食堂"), ("微信钱包", "CREDIT", 640, "食堂")], "日常"),
        ("11-19", "外卖聚餐", [("餐饮支出", "DEBIT", 270, "聚餐"), ("微信钱包", "CREDIT", 270, "聚餐")], "日常"),
        ("11-10", "学习资料", [("学习支出", "DEBIT", 80, "资料"), ("支付宝", "CREDIT", 80, "资料")], "学习"),
        ("11-15", "交通出行", [("交通支出", "DEBIT", 120, "通勤"), ("支付宝", "CREDIT", 120, "通勤")], "日常"),
        ("11-21", "日用购物", [("购物支出", "DEBIT", 250, "日用品"), ("支付宝", "CREDIT", 250, "日用品")], "日常"),
        ("11-22", "话费充值", [("通讯支出", "DEBIT", 60, "话费"), ("微信钱包", "CREDIT", 60, "话费")], "固定支出"),
        ("11-26", "周末娱乐", [("娱乐支出", "DEBIT", 200, "娱乐"), ("微信钱包", "CREDIT", 200, "娱乐")], "日常"),
        ("11-28", "兼职收入", [("支付宝", "DEBIT", 600, "兼职"), ("兼职收入", "CREDIT", 600, "兼职")], "兼职"),
    ]),
    ("2026-12", [
        ("12-01", "12月生活费", [("微信钱包", "DEBIT", 1800, "生活费"), ("生活费收入", "CREDIT", 1800, "生活费")], "固定支出"),
        ("12-05", "奖学金", [("银行卡", "DEBIT", 1500, "奖学金"), ("奖学金收入", "CREDIT", 1500, "奖学金")], "固定支出"),
        ("12-06", "食堂餐饮", [("餐饮支出", "DEBIT", 660, "食堂"), ("微信钱包", "CREDIT", 660, "食堂")], "日常"),
        ("12-18", "期末聚餐", [("餐饮支出", "DEBIT", 300, "聚餐"), ("微信钱包", "CREDIT", 300, "聚餐")], "日常"),
        ("12-08", "复习资料", [("学习支出", "DEBIT", 150, "资料"), ("支付宝", "CREDIT", 150, "资料")], "学习"),
        ("12-15", "交通出行", [("交通支出", "DEBIT", 150, "通勤"), ("支付宝", "CREDIT", 150, "通勤")], "日常"),
        ("12-20", "双十二购物", [("购物支出", "DEBIT", 400, "网购"), ("支付宝", "CREDIT", 400, "网购")], "日常"),
        ("12-22", "话费充值", [("通讯支出", "DEBIT", 60, "话费"), ("微信钱包", "CREDIT", 60, "话费")], "固定支出"),
        ("12-26", "周末娱乐", [("娱乐支出", "DEBIT", 160, "娱乐"), ("微信钱包", "CREDIT", 160, "娱乐")], "日常"),
        ("12-28", "兼职收入", [("支付宝", "DEBIT", 450, "兼职"), ("兼职收入", "CREDIT", 450, "兼职")], "兼职"),
    ]),
]

ACCOUNTS = {}
TAGS = {}


def main():
    global _token, ACCOUNTS, TAGS
    _token = req("POST", "/api/auth/login",
                 {"username": USERNAME, "password": PASSWORD})["token"]

    get_accounts = lambda: req("GET", "/api/accounts") or []
    for name, typ in [("生活费收入", "INCOME"), ("奖学金收入", "INCOME"),
                      ("学习支出", "EXPENSE"), ("住宿支出", "EXPENSE"),
                      ("娱乐支出", "EXPENSE"), ("通讯支出", "EXPENSE")]:
        ensure(get_accounts, name, {"name": name, "type": typ, "balance": 0, "enabled": True,
                                    "remark": "大学生消费演示"},
               lambda p: req("POST", "/api/accounts", p))
    ACCOUNTS = {a["name"]: a["id"] for a in get_accounts()}

    get_tags = lambda: req("GET", "/api/tags") or []
    for name in ["日常", "固定支出", "学习", "兼职"]:
        ensure(get_tags, name, {"name": name}, lambda p: req("POST", "/api/tags", p))
    TAGS = {t["name"]: t["id"] for t in get_tags()}

    get_categories = lambda: req("GET", "/api/categories") or []
    for name, typ in [("餐饮支出", "EXPENSE"), ("交通支出", "EXPENSE"), ("购物支出", "EXPENSE"),
                      ("学习支出", "EXPENSE"), ("住宿支出", "EXPENSE"),
                      ("娱乐支出", "EXPENSE"), ("通讯支出", "EXPENSE"),
                      ("生活费收入", "INCOME"), ("兼职收入", "INCOME"), ("奖学金收入", "INCOME")]:
        ensure(get_categories, name, {"name": name, "type": typ, "enabled": True},
               lambda p: req("POST", "/api/categories", p))
    cats = {c["name"]: c["id"] for c in get_categories()}

    # 幂等：先删除 2026-09~12 的旧凭证（删除接口会自动回滚科目余额）
    old = req("GET", "/api/vouchers?start=2026-09-01&end=2026-12-31&size=100")
    for v in old["records"]:
        req("DELETE", "/api/vouchers/%s" % v["id"])
    print("已清理 %d 张旧凭证" % old["total"])

    # 预算列表接口必须带 month 参数
    for month, _ in PLAN:
        for b in req("GET", "/api/budgets?month=" + month) or []:
            req("DELETE", "/api/budgets/%s" % b["id"])

    count = 0
    for month, items in PLAN:
        for day, remark, entries, tag in items:
            req("POST", "/api/vouchers", {
                "voucherDate": month[:4] + "-" + day,
                "remark": remark,
                "entries": [e(*x) for x in entries],
                "tagIds": [TAGS[tag]],
            })
            count += 1
    print("已写入 %d 张大学生消费凭证" % count)

    for name, amount in [("餐饮支出", 900), ("购物支出", 500), ("娱乐支出", 300)]:
        req("POST", "/api/budgets",
            {"categoryId": cats[name], "month": "2026-12", "amount": amount})

    ov = req("GET", "/api/analysis/overview")
    trend = req("GET", "/api/analysis/trend")["data"]
    pie = req("GET", "/api/analysis/expense-pie")["data"]
    assets = req("GET", "/api/analysis/assets")
    total = req("GET", "/api/vouchers?size=1")["total"]
    print("===== 验证 =====")
    print("总览:", ov)
    print("趋势:", [(t["month"], t["income"], t["expense"]) for t in trend])
    print("支出饼图:", [(p["name"], p["value"]) for p in pie])
    print("资产负债:", assets)
    print("凭证数:", total)


if __name__ == "__main__":
    main()

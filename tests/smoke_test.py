"""Ledger system automated smoke test.

Run:
    python3 tests/smoke_test.py

Uses the preloaded test account testcsq01 / <your-password>.
"""

import json
import os
import subprocess
import urllib.error
import urllib.parse
import urllib.request

BASE = "http://localhost:8099"
USERNAME = "testcsq01"
PASSWORD = "<your-password>"

results = []
token = ""


def request(method, path, body=None, use_token=True, raw=False):
    url = BASE + path
    headers = {}
    data = None
    if body is not None:
        data = json.dumps(body, ensure_ascii=False).encode("utf-8")
        headers["Content-Type"] = "application/json"
    if use_token and token:
        headers["Authorization"] = "Bearer " + token
    req = urllib.request.Request(url, data=data, headers=headers, method=method)
    try:
        with urllib.request.urlopen(req, timeout=15) as resp:
            content = resp.read()
            ctype = resp.headers.get("Content-Type", "")
            status = resp.status
    except urllib.error.HTTPError as exc:
        content = exc.read()
        ctype = exc.headers.get("Content-Type", "")
        status = exc.code
    if raw:
        return status, content, ctype
    try:
        return status, json.loads(content.decode("utf-8")), ctype
    except Exception:
        return status, content.decode("utf-8", "replace"), ctype


def check(name, ok, detail=""):
    results.append((name, bool(ok), detail))
    print(("PASS  " if ok else "FAIL  ") + name + ("  " + detail if detail else ""))


def ok_code(resp, code=200):
    return resp[0] == 200 and isinstance(resp[1], dict) and resp[1].get("code") == code


def num(value):
    return float(value)


def main():
    global token

    print("=== Ledger smoke test ===\n")

    status, html, _ = request("GET", "/", use_token=False, raw=True)
    check("T01 首页可访问", status == 200 and b"index" in html.lower(), "HTTP %s" % status)

    resp = request("GET", "/api/accounts", use_token=False)
    check("T01 未登录拦截", ok_code(resp, 401), str(resp[1]))

    resp = request("POST", "/api/auth/login", {"username": USERNAME, "password": "wrong"}, use_token=False)
    check("T02 错误密码被拒绝", ok_code(resp, 400), str(resp[1]))

    resp = request("POST", "/api/auth/login", {"username": USERNAME, "password": PASSWORD}, use_token=False)
    if ok_code(resp) and resp[1].get("data", {}).get("token"):
        token = resp[1]["data"]["token"]
        check("T02 正确登录获取 Token", True, "userInfo=%s" % resp[1]["data"].get("userInfo", {}).get("username"))
    else:
        check("T02 正确登录获取 Token", False, str(resp[1]))
        return

    resp = request("GET", "/api/user/profile")
    check("T03 个人资料查询", ok_code(resp) and resp[1]["data"].get("username") == USERNAME, str(resp[1].get("data")))

    resp = request("PUT", "/api/user/password", {"oldPassword": "wrong", "newPassword": "test9999"})
    check("T03 修改密码校验原密码", ok_code(resp, 400), str(resp[1]))

    resp = request("GET", "/api/accounts")
    accounts = resp[1].get("data", []) if ok_code(resp) else []
    names = {a["name"] for a in accounts}
    expected = {"现金", "银行卡", "微信钱包", "支付宝", "花呗", "信用卡", "净资产", "工资收入", "红包收入", "兼职收入", "餐饮支出", "交通支出", "购物支出"}
    check("T04 13个预置科目", expected.issubset(names), "共 %d 个科目" % len(accounts))

    if accounts:
        resp = request("GET", "/api/accounts/%s" % accounts[0]["id"])
        check("T04 科目详情", ok_code(resp), str(resp[1].get("message")))

    resp = request("POST", "/api/accounts", {"name": "自动化测试科目", "type": "ASSET", "balance": 0})
    if ok_code(resp):
        temp_id = resp[1]["data"]
        check("T04 新增科目", True, "id=%s" % temp_id)
        resp = request("PUT", "/api/accounts/%s" % temp_id, {"name": "自动化测试科目-改", "type": "ASSET", "balance": 0})
        check("T04 编辑科目", ok_code(resp), str(resp[1].get("message")))
        resp = request("POST", "/api/accounts/%s/toggle" % temp_id)
        check("T04 停用/启用科目", ok_code(resp), str(resp[1].get("message")))
    else:
        check("T04 新增科目", False, str(resp[1]))

    resp = request("POST", "/api/categories", {"name": "自动化测试分类", "type": "EXPENSE", "enabled": True})
    if ok_code(resp):
        cat_id = resp[1]["data"]
        resp = request("GET", "/api/categories?type=EXPENSE")
        check("T05 分类新增与筛选", ok_code(resp) and any(c["id"] == cat_id for c in resp[1]["data"]), str(resp[1].get("message")))
        resp = request("DELETE", "/api/categories/%s" % cat_id)
        check("T05 删除分类", ok_code(resp), str(resp[1].get("message")))
    else:
        check("T05 分类新增与筛选", False, str(resp[1]))

    resp = request("POST", "/api/tags", {"name": "自动化测试标签"})
    if ok_code(resp):
        tag_id = resp[1]["data"]
        resp = request("GET", "/api/tags")
        check("T06 标签新增与列表", ok_code(resp) and any(t["id"] == tag_id for t in resp[1]["data"]), str(resp[1].get("message")))
        resp = request("DELETE", "/api/tags/%s" % tag_id)
        check("T06 删除标签", ok_code(resp), str(resp[1].get("message")))
    else:
        check("T06 标签新增与列表", False, str(resp[1]))

    resp = request("GET", "/api/vouchers?current=1&size=50")
    vouchers = resp[1].get("data", {}).get("records", []) if ok_code(resp) else []
    check("T07 凭证列表", ok_code(resp) and len(vouchers) >= 4, "共 %d 条凭证" % len(vouchers))
    if vouchers:
        resp = request("GET", "/api/vouchers/%s" % vouchers[0]["id"])
        check("T07 凭证详情", ok_code(resp) and len(resp[1]["data"].get("entries", [])) >= 2, str(resp[1].get("message")))

    bank = next(a for a in accounts if a["name"] == "银行卡")
    salary = next(a for a in accounts if a["name"] == "工资收入")
    resp = request("POST", "/api/vouchers", {
        "voucherDate": "2026-12-01",
        "remark": "借贷不平衡测试",
        "entries": [
            {"accountId": bank["id"], "direction": "DEBIT", "amount": 100},
            {"accountId": salary["id"], "direction": "CREDIT", "amount": 90},
        ],
    })
    check("T14 借贷不平衡被拒绝", ok_code(resp, 400) and "借贷不平衡" in resp[1].get("message", ""), str(resp[1]))

    before = bank["balance"]
    resp = request("POST", "/api/vouchers", {
        "voucherDate": "2026-12-01",
        "remark": "自动化测试临时凭证",
        "entries": [
            {"accountId": bank["id"], "direction": "DEBIT", "amount": 1},
            {"accountId": salary["id"], "direction": "CREDIT", "amount": 1},
        ],
    })
    if ok_code(resp):
        temp_voucher = resp[1]["data"]
        resp = request("DELETE", "/api/vouchers/%s" % temp_voucher)
        after = request("GET", "/api/accounts/%s" % bank["id"])[1]["data"]["balance"]
        check("T08 新增凭证并删除回滚余额", ok_code(resp) and str(after) == str(before), "删除前余额=%s 删除后=%s" % (before, after))
    else:
        check("T08 新增凭证并删除回滚余额", False, str(resp[1]))

    resp = request("GET", "/api/bills")
    bills = resp[1].get("data", {}).get("records", []) if ok_code(resp) else []
    check("T09 账单流水", ok_code(resp) and len(bills) >= 4, "共 %d 条" % len(bills))

    resp = request("GET", "/api/bills?type=" + urllib.parse.quote("支出"))
    expense_bills = resp[1].get("data", {}).get("records", []) if ok_code(resp) else []
    check("T09 按类型筛选", ok_code(resp) and len(expense_bills) >= 2, "支出 %d 条" % len(expense_bills))

    resp = request("GET", "/api/bills?keyword=" + urllib.parse.quote("工资"))
    keyword_bills = resp[1].get("data", {}).get("records", []) if ok_code(resp) else []
    check("T09 按关键词筛选", ok_code(resp) and len(keyword_bills) >= 1, "命中 %d 条" % len(keyword_bills))

    status, content, ctype = request("GET", "/api/bills/export", raw=True)
    check("T10 导出Excel", status == 200 and content[:2] == b"PK" and "spreadsheet" in ctype, "HTTP %s, %d bytes, %s" % (status, len(content), ctype))

    resp = request("GET", "/api/analysis/overview")
    data = resp[1].get("data", {}) if ok_code(resp) else {}
    check("T11 收支总览", num(data.get("income", -1)) == 5000 and num(data.get("expense", -1)) == 100 and num(data.get("balance", -1)) == 4900, str(data))

    resp = request("GET", "/api/analysis/expense-pie")
    pie = resp[1].get("data", {}).get("data", []) if ok_code(resp) else []
    check("T11 支出饼图", {p["name"]: num(p["value"]) for p in pie} == {"餐饮支出": 68, "交通支出": 32}, str(pie))

    resp = request("GET", "/api/analysis/trend")
    trend = resp[1].get("data", {}).get("data", []) if ok_code(resp) else []
    check("T11 收支趋势", any(t.get("month") == "2026-12" and num(t.get("income", -1)) == 5000 and num(t.get("expense", -1)) == 100 for t in trend), str(trend))

    resp = request("GET", "/api/analysis/category-compare")
    compare = resp[1].get("data", {}).get("data", []) if ok_code(resp) else []
    check("T11 分类对比", len(compare) >= 2, str(compare))

    resp = request("GET", "/api/analysis/assets")
    assets = resp[1].get("data", {}) if ok_code(resp) else {}
    check("T11 资产负债", num(assets.get("asset", -1)) == 4900 and num(assets.get("liability", -1)) == 0, str(assets))

    resp = request("GET", "/api/budgets?month=2026-12")
    budgets = resp[1].get("data", []) if ok_code(resp) else []
    check("T12 预算列表", ok_code(resp) and any(b.get("categoryName") == "餐饮支出" and num(b.get("amount", -1)) == 200 for b in budgets), str(budgets))

    # Data isolation with a second user.
    resp = request("POST", "/api/auth/register", {"username": "testcsq02", "password": PASSWORD, "nickname": "隔离测试"}, use_token=False)
    if not ok_code(resp):
        resp = request("POST", "/api/auth/login", {"username": "testcsq02", "password": PASSWORD}, use_token=False)
    if ok_code(resp) or ok_code(request("POST", "/api/auth/login", {"username": "testcsq02", "password": PASSWORD}, use_token=False)):
        login2 = request("POST", "/api/auth/login", {"username": "testcsq02", "password": PASSWORD}, use_token=False)
        token2 = login2[1]["data"]["token"]
        saved = token
        token = token2
        resp2 = request("GET", "/api/vouchers")
        token = saved
        check("T13 用户数据隔离", ok_code(resp2) and resp2[1]["data"]["total"] == 0, "第二用户凭证数=%s" % resp2[1].get("data", {}).get("total"))
    else:
        check("T13 用户数据隔离", False, "无法登录第二用户")

    # Excel import is expected to be unimplemented.
    boundary = "----ledger-smoke-boundary"
    multipart = (
        "--%s\r\n" % boundary
        + 'Content-Disposition: form-data; name="file"; filename="test.xlsx"\r\n'
        + "Content-Type: application/vnd.openxmlformats-officedocument.spreadsheetml.sheet\r\n\r\n"
        + "PK\x03\x04dummy"
        + "\r\n--%s--\r\n" % boundary
    ).encode("utf-8")
    req = urllib.request.Request(
        BASE + "/api/bills/import",
        data=multipart,
        headers={
            "Authorization": "Bearer " + token,
            "Content-Type": "multipart/form-data; boundary=" + boundary,
        },
        method="POST",
    )
    try:
        with urllib.request.urlopen(req, timeout=15) as resp:
            status = resp.status
            body = resp.read().decode("utf-8", "replace")
    except urllib.error.HTTPError as exc:
        status = exc.code
        body = exc.read().decode("utf-8", "replace")
    except Exception:
        status = 0
        body = ""
    try:
        payload = json.loads(body)
        code = payload.get("code")
    except Exception:
        code = None
    check("T15 Excel导入未实现", code in (400, 405, 500) or status in (400, 405, 500), "HTTP %s code=%s" % (status, code))

    # Personal center build artifacts.
    static_dir = os.path.join(os.path.dirname(os.path.dirname(os.path.abspath(__file__))), "src", "main", "resources", "static", "assets")
    profile_assets = [f for f in os.listdir(static_dir) if f.startswith("Profile-") and f.endswith(".js")] if os.path.isdir(static_dir) else []
    status, _, _ = request("GET", "/profile", use_token=False, raw=True)
    check("前端 /profile 路由", status == 200, "HTTP %s" % status)
    if profile_assets:
        status, _, _ = request("GET", "/assets/" + profile_assets[0], use_token=False, raw=True)
        check("个人中心页面资源", status == 200, profile_assets[0])
    else:
        check("个人中心页面资源", False, "未找到 Profile-*.js")

    # Clean up temporary accounts created by this script.
    tests_dir = os.path.dirname(os.path.abspath(__file__))
    java = "F:/jdk-21/bin/java.exe"
    jar = "F:/apache-maven-3.9.9/respository/com/mysql/mysql-connector-j/8.3.0/mysql-connector-j-8.3.0.jar"
    helper = os.path.join(tests_dir, "DeleteTestAccount.java")
    if os.path.exists(java) and os.path.exists(jar) and os.path.exists(helper):
        subprocess.run([java, "-cp", jar, "DeleteTestAccount.java"], cwd=tests_dir,
                       stdout=subprocess.DEVNULL, stderr=subprocess.DEVNULL, check=False)

    passed = sum(1 for _, ok, _ in results if ok)
    print("\n=== Summary: %d/%d passed ===" % (passed, len(results)))
    if passed != len(results):
        print("Failed cases:")
        for name, ok, detail in results:
            if not ok:
                print(" -", name, detail)


if __name__ == "__main__":
    main()

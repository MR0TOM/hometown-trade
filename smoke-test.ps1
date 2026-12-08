$ErrorActionPreference = "Stop"
$base = "http://127.0.0.1:8080"
$script:pass = 0
$script:fail = 0

function Check($ok, $msg) {
    if ($ok) { $script:pass++; Write-Output ("  [PASS] " + $msg) }
    else { $script:fail++; Write-Output ("  [FAIL] " + $msg) }
}
function Post($url, $body, $token) {
    $headers = @{}
    if ($token) { $headers["Authorization"] = "Bearer $token" }
    Invoke-RestMethod -Uri ($base + $url) -Method Post -ContentType "application/json; charset=utf-8" -Body ([System.Text.Encoding]::UTF8.GetBytes(($body | ConvertTo-Json -Depth 6))) -Headers $headers
}
function GetApi($url, $token) {
    $headers = @{}
    if ($token) { $headers["Authorization"] = "Bearer $token" }
    Invoke-RestMethod -Uri ($base + $url) -Headers $headers
}
function Put($url, $body, $token) {
    $headers = @{}
    if ($token) { $headers["Authorization"] = "Bearer $token" }
    Invoke-RestMethod -Uri ($base + $url) -Method Put -ContentType "application/json; charset=utf-8" -Body ([System.Text.Encoding]::UTF8.GetBytes(($body | ConvertTo-Json -Depth 6))) -Headers $headers
}

Write-Output "== 1 匿名浏览：商品列表 =="
$p = GetApi "/api/products?pageNum=1&pageSize=4&sort=sales"
Check ($p.code -eq 200 -and $p.data.total -gt 0) ("商品列表 code={0} total={1} 首条={2}" -f $p.code, $p.data.total, $p.data.list[0].name)

Write-Output "== 2 匿名浏览：商品详情与评价 =="
$d = GetApi "/api/products/1"
Check ($d.code -eq 200 -and $d.data.images.Count -ge 1) ("详情 name={0} 详情图={1} 店铺={2}" -f $d.data.name, $d.data.images.Count, $d.data.shopName)
$rv = GetApi "/api/products/1/reviews?pageNum=1&pageSize=5"
Check ($rv.code -eq 200) ("评价列表 total={0}" -f $rv.data.total)

Write-Output "== 3 匿名浏览：首页聚合与分类 =="
$homeData = GetApi "/api/home"
Check ($homeData.code -eq 200 -and $homeData.data.hotProducts.Count -gt 0) ("首页 热销={0} 分类={1}" -f $homeData.data.hotProducts.Count, $homeData.data.categories.Count)
$cats = GetApi "/api/categories"
Check ($cats.code -eq 200) ("分类树 顶级={0}" -f $cats.data.Count)

Write-Output "== 4 买家登录 =="
$login = Post "/api/auth/login" @{ username = "buyer01"; password = "123456" }
Check ($login.code -eq 200 -and $login.data.user.roleCode -eq "USER") ("登录 role={0} nickname={1}" -f $login.data.user.roleCode, $login.data.user.nickname)
$buyerToken = $login.data.token

Write-Output "== 5 登录态：当前用户与购物车 =="
$me = GetApi "/api/auth/me" $buyerToken
Check ($me.code -eq 200 -and $me.data.username -eq "buyer01") ("/auth/me username={0}" -f $me.data.username)
$cart = GetApi "/api/cart" $buyerToken
if ($cart.data.Count -eq 0) {
    Post "/api/cart" @{ productId = 7; quantity = 1 } $buyerToken | Out-Null
    $cart = GetApi "/api/cart" $buyerToken
}
Check ($cart.code -eq 200 -and $cart.data.Count -gt 0) ("购物车行数={0}" -f $cart.data.Count)
$cartIds = @($cart.data | Where-Object { $_.checked -eq 1 } | ForEach-Object { $_.id })
if ($cartIds.Count -eq 0) { $cartIds = @($cart.data[0].id) }

Write-Output "== 6 创建订单（购物车结算）=="
$addr = GetApi "/api/addresses" $buyerToken
$addressId = if ($addr.data.Count -gt 0) { $addr.data[0].id } else { 1 }
$order = Post "/api/orders" @{ addressId = $addressId; cartIds = $cartIds; remark = "接口冒烟测试单" } $buyerToken
Check ($order.code -eq 200 -and $order.data.Count -ge 1) ("创建订单 code={0} 订单数={1} ids={2}" -f $order.code, $order.data.Count, ($order.data -join ","))
$orderId = $order.data[0]

Write-Output "== 7 订单详情与运费规则 =="
$od = GetApi "/api/orders/$orderId" $buyerToken
$expectFreight = if ($od.data.totalAmount -ge 99) { 0 } else { 6 }
Check ($od.data.freight -eq $expectFreight) ("订单额={0} 运费={1} 应付={2}" -f $od.data.totalAmount, $od.data.freight, $od.data.payAmount)

Write-Output "== 8 支付订单 =="
$pay = Post "/api/orders/$orderId/pay" @{} $buyerToken
Check ($pay.code -eq 200) ("支付 code={0} msg={1}" -f $pay.code, $pay.message)
$od2 = GetApi "/api/orders/$orderId" $buyerToken
Check ($od2.data.status -eq 1) ("支付后状态={0}（1=待发货）" -f $od2.data.status)

Write-Output "== 9 下单后立即取消 =="
$order2 = Post "/api/orders" @{ addressId = $addressId; productId = 7; quantity = 1; remark = "取消测试单" } $buyerToken
if ($order2.code -eq 200) {
    $cancel = Post ("/api/orders/" + $order2.data[0] + "/cancel") @{} $buyerToken
    Check ($cancel.code -eq 200) ("取消订单 code={0} msg={1}" -f $cancel.code, $cancel.message)
} else {
    Check $false ("直购下单失败：" + $order2.message)
}

Write-Output "== 10 商家登录 / 看板 / 发货 =="
$sl = Post "/api/auth/login" @{ username = "seller01"; password = "123456" }
Check ($sl.code -eq 200 -and $sl.data.user.roleCode -eq "SELLER") ("商家登录 shopId={0} shop={1}" -f $sl.data.user.shopId, $sl.data.user.shopName)
$sellerToken = $sl.data.token
$stats = GetApi "/api/seller/stats" $sellerToken
Check ($stats.code -eq 200) ("商家看板 商品={0} 订单={1} 待发货={2} 今日订单={3} 今日金额={4}" -f $stats.data.productCount, $stats.data.orderCount, $stats.data.pendingShipCount, $stats.data.todayOrderCount, $stats.data.todayAmount)
$so = GetApi "/api/seller/orders?pageNum=1&pageSize=20" $sellerToken
$toShip = @($so.data.list | Where-Object { $_.status -eq 1 })
if ($toShip.Count -gt 0) {
    $ship = Post ("/api/seller/orders/" + $toShip[0].id + "/ship") @{} $sellerToken
    Check ($ship.code -eq 200) ("发货 code={0} msg={1}" -f $ship.code, $ship.message)
} else {
    $ship = Post ("/api/seller/orders/" + $orderId + "/ship") @{} $sellerToken
    Check ($ship.code -eq 200 -or $ship.code -eq 403 -or $ship.code -eq 4003) ("发货 code={0} msg={1}（无可发订单时跨店请求被拒绝属预期）" -f $ship.code, $ship.message)
}

Write-Output "== 11 管理员登录 / 平台统计 =="
$ad = Post "/api/auth/login" @{ username = "admin"; password = "admin123" }
Check ($ad.code -eq 200 -and $ad.data.user.roleCode -eq "ADMIN") ("管理员登录 nickname={0}" -f $ad.data.user.nickname)
$adminToken = $ad.data.token
$as = GetApi "/api/admin/stats" $adminToken
Check ($as.code -eq 200) ("平台统计 用户={0} 店铺={1} 商品={2} 订单={3} 成交额={4}" -f $as.data.userCount, $as.data.shopCount, $as.data.productCount, $as.data.orderCount, $as.data.totalAmount)

Write-Output "== 12 管理员：用户禁用与恢复 =="
$us = GetApi "/api/admin/users?pageNum=1&pageSize=20" $adminToken
$target = @($us.data.list | Where-Object { $_.roleCode -eq "USER" -and $_.username -eq "buyer02" })[0]
$dis = Put ("/api/admin/users/" + $target.id + "/status?status=0") @{} $adminToken
Check ($dis.code -eq 200) ("禁用 buyer02 code={0}" -f $dis.code)
$en = Put ("/api/admin/users/" + $target.id + "/status?status=1") @{} $adminToken
Check ($en.code -eq 200) ("恢复 buyer02 code={0}" -f $en.code)

Write-Output "== 13 权限校验：买家访问管理端应 403 =="
try {
    $forbidden = GetApi "/api/admin/stats" $buyerToken
    Check ($forbidden.code -ne 200) ("管理端被拦截 code={0}" -f $forbidden.code)
} catch {
    Check ($true) ("管理端被拦截：" + $_.Exception.Response.StatusCode)
}

Write-Output "== 14 未登录访问购物车应 401 =="
$u = GetApi "/api/cart"
Check ($u.code -eq 401) ("未登录被拦截 code={0} msg={1}" -f $u.code, $u.message)

Write-Output ("== 汇总：通过 {0} 项，失败 {1} 项 ==" -f $script:pass, $script:fail)
if ($script:fail -gt 0) { exit 1 }
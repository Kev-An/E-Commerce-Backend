# API Examples

Default admin seed:

```text
email: admin@commerce.dev
password: Admin@12345
```

## Register

```powershell
curl.exe -X POST http://localhost:8080/api/auth/register `
  -H "Content-Type: application/json" `
  -d "{\"fullName\":\"Kevin User\",\"email\":\"kevin@example.com\",\"password\":\"Password@123\"}"
```

## Login

```powershell
$login = curl.exe -s -X POST http://localhost:8080/api/auth/login `
  -H "Content-Type: application/json" `
  -d "{\"email\":\"kevin@example.com\",\"password\":\"Password@123\"}" | ConvertFrom-Json
$token = $login.token
```

## List Products

```powershell
curl.exe http://localhost:8080/api/products
```

## Add Cart Item

Replace `PRODUCT_ID` with a product id from the product list.

```powershell
curl.exe -X POST http://localhost:8080/api/cart/items `
  -H "Authorization: Bearer $token" `
  -H "Content-Type: application/json" `
  -d "{\"productId\":\"PRODUCT_ID\",\"quantity\":2}"
```

## Checkout

```powershell
curl.exe -X POST http://localhost:8080/api/orders/checkout `
  -H "Authorization: Bearer $token"
```

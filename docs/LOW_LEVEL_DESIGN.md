# Low Level Design

## Layers

- Resource/Controller: accepts HTTP requests, validates role/ownership headers, maps request payloads.
- Service: owns business rules and transaction boundaries.
- Repository: Spring Data JPA database access.
- Entity: database table mapping.
- Gateway Filter: validates JWT and forwards authenticated identity headers.

## Authorization Rules

| Area | Rule |
| --- | --- |
| Public catalog reads | No login required |
| Customer cart/wallet/wishlist/profile/orders/notifications | `X-User-Id` must match path/body `userId` |
| Admin APIs | `X-User-Role` must be `ADMIN` |
| Book writes | Admin only |
| Review moderation | Admin only |

## Important Classes

- `JwtAuthenticationGatewayFilterFactory`: gateway JWT and role policy.
- `AuthServiceImpl`: registration, login, profile and address logic.
- `BookServiceImpl`: catalog, search, stock, rating logic.
- `CartService`: cart item and total logic.
- `OrderService`: order placement, status, invoice, notification calls.
- `WalletService`: balance and statement logic.
- `ReviewService`: review moderation and book rating update.

## Runtime Configuration

Secrets are supplied through environment variables:

- `JWT_SECRET`
- `MYSQL_ROOT_PASSWORD`
- `GITHUB_CLIENT_ID`
- `GITHUB_CLIENT_SECRET`
- `CLOUDINARY_*`
- `SPRING_MAIL_*`
- `RAZORPAY_*`

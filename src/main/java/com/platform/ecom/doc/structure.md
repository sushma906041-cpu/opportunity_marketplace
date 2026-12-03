flowchart TD
U[User / Customer] --> C[Cart]
C --> CI[CartItem]
CI --> P[Product]
P --> I[Inventory]
U --> O[Order]
O --> OI[OrderItem]
O --> OA[OrderAddress]
O --> OH[OrderStatusHistory]
P --> R[ProductReview]
U --> R
S[Store] --> C
S --> O
S --> R
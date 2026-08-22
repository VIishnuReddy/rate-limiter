# Rate Limiter

A thread-safe Java Rate Limiter implementation demonstrating multiple rate-limiting algorithms using the **Strategy Design Pattern**.

The project currently supports:

- Fixed Window
- Sliding Window
- Token Bucket
- Concurrent request handling using `ConcurrentHashMap`
- Per-user rate-limit state
- Rate-limit responses with remaining requests and retry information

---

## Architecture

The `RateLimiter` acts as the entry point and delegates the actual rate-limiting logic to a configurable `RateLimitStrategy`.

This implementation is an in-memory, single-instance rate limiter.

Client
   ↓
RateLimiter
   ↓
ConcurrentHashMap

The state exists inside the JVM.

Therefore, if multiple application instances are deployed:

Client
   ↓
Load Balancer
   ├── Server 1 → Local Map
   ├── Server 2 → Local Map
   └── Server 3 → Local Map

each server would maintain independent rate-limit state.

This means the current implementation is not a distributed rate limiter.

Future Improvements

Possible extensions for a distributed production system:

Clients
   ↓
Load Balancer
   ↓
Multiple API Gateway / Application Instances
   ↓
Shared Redis

Redis could maintain shared rate-limit state across instances.

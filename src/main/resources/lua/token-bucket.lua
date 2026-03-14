-- KEYS[1] = ratelimit:{user_ip}
-- ARGS[1] = Current time in ms
-- ARGS[2] = Capacity
-- ARGS[3] = Refill rate per ms
-- ARGS[4] = Tokens required
-- ARGS[5] = TTL seconds

local key = KEYS[1]

local now = tonumber(ARGV[1])
local capacity = tonumber(ARGV[2])
local refill_rate = tonumber(ARGV[3])
local tokens_required = tonumber(ARGV[4])
local ttl = tonumber(ARGV[5])

-- get existing data
local tokens = redis.call("HGET", key, "tokens")
local last_refill_ts = redis.call("HGET", key, "last_refill_ts")

-- create if missing
if not tokens then 
    tokens = capacity
    last_refill_ts = now
end

-- calculkate refill
local elapsed = now - last_refill_ts

if elapsed > 0 then
    local refill = elapsed * refill_rate
    tokens = math.min(capacity, tokens + refill)
end

local allowed = 0

-- check if enough tokens
if tokens >= tokens_required then
    tokens = tokens - tokens_required
    allowed = 1
end

-- update token state
redis.call("HSET", key,
    "tokens", tokens,
    "last_refill_ts", now
)

redis.call("EXPIRE", key, ttl)

return allowed


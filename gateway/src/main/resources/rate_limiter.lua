-- KEYS[1]: Rate limit key (e.g., rate_limit:user-uuid)
-- ARGV[1]: Current timestamp (Unix milliseconds)
-- ARGV[2]: Window duration (milliseconds, e.g., 60000 for 1 minute)
-- ARGV[3]: Max allowed requests per window (e.g., 100)

local key = KEYS[1]
local now = tonumber(ARGV[1])
local window = tonumber(ARGV[2])
local max_requests = tonumber(ARGV[3])
local clear_before = now - window

-- 1. Remove timestamps outside the current sliding window
redis.call('ZREMRANGEBYSCORE', key, '-inf', clear_before)

-- 2. Count requests remaining in the window
local current_requests = redis.call('ZCARD', key)

-- 3. Check if rate limit is exceeded
if current_requests < max_requests then
    -- Add current request timestamp to the Sorted Set (use score and value as timestamp)
    redis.call('ZADD', key, now, now .. '-' .. redis.call('INCR', key .. ':seq'))
    -- Set TTL to auto-cleanup the key if idle
    redis.call('PEXPIRE', key, window)
    return {1, max_requests - current_requests - 1} -- Allowed: [Status = 1, Remaining]
else
    return {0, 0} -- Denied: [Status = 0, Remaining = 0]
end
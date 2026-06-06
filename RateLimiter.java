import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Map;

class RateLimiter {

    public static void main(String[] args) {
        System.out.println(allowRequest("user1", 1));  // true
        System.out.println(allowRequest("user1", 2));  // true
        System.out.println(allowRequest("user1", 3));  // true
        System.out.println(allowRequest("user1", 3));  // false
        System.out.println(allowRequest("user1", 4));  // false (4th request within 10 seconds)
        System.out.println(allowRequest("user1", 12)); // true (first request at timestamp 1 is now outside the 10-second window)
        System.out.println(allowRequest("user2", 1)); // true
    }

//     Slower - LinkedList based
//     Queue<Integer> queue = new LinkedList<>();
//     Faster - ArrayDeque based
//     Deque<Integer> deque = new ArrayDeque<>();

    // Each user gets their own sliding window (deque of timestamps)
    static Map<String, Deque<Integer>> userWindows = new HashMap<>();

    public static boolean allowRequest(String userId, int timestamp) {
        System.out.println("allowRequest -> userId=" + userId + ", timestamp=" + timestamp + ", windows=" + userWindows);
        // Step 1: Initialize window for new users
        userWindows.putIfAbsent(userId, new ArrayDeque<>());

        Deque<Integer> userWindow = userWindows.get(userId);

        // Step 2: Evict timestamps outside the 10-second window
        // window is [timestamp - 10 + 1, timestamp] i.e. evict if <= timestamp - 10
        while (!userWindow.isEmpty() && userWindow.peekFirst() <= timestamp - 10) {
            userWindow.pollFirst();
        }

        // Step 3: Check if request is within limit
        if (userWindow.size() < 3) {
            userWindow.offerLast(timestamp);
            return true;
        }

        // Step 4: Limit exceeded
        return false;
    }
}

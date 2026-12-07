
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;

class Solution {

    /**
     * Find unique numbers from the list. First iterate and count the occurunce
     * from items of the list. Then check the counter, if the counter is 1, then
     * add the number to the result list.
     */
    public static List<Integer> findUniqueNumbers(List<Integer> numbers) {
        // iterate and count the occurence of item from the list
        Map<Integer, Integer> counterMap = new HashMap<>();
        for (int n : numbers) {
            counterMap.put(n, counterMap.getOrDefault(n, 0) + 1);
        }

        // check for the unique occurence, counter only 1
        List<Integer> uniqueNumbers = new ArrayList<>();
        for (Map.Entry<Integer, Integer> entry : counterMap.entrySet()) {
            if (entry.getValue() == 1) {
                uniqueNumbers.add(entry.getKey());
            }
        }
        return uniqueNumbers;
    }

    /**
     * Find unique numbers from the list using stream and functional
     * programming.
     */
    public static List<Integer> findUniqueNumbersWithStream(List<Integer> numbers) {
        return numbers.stream()
                .collect(Collectors.groupingBy(Function.identity(), LinkedHashMap::new, Collectors.counting()))
                .entrySet().stream()
                .filter(entry -> entry.getValue() == 1)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * Summarize the two max numbers from the list. First iterate and find the
     * max number and second max number. Then return the sum of the two max
     * numbers.
     */
    public static int findMaxSum(List<Integer> numbers) {
        int firstMax = 0, secondMax = 0;
        for (int n : numbers) {
            if (n > firstMax) {
                secondMax = firstMax;
                firstMax = n;
            } else if (n > secondMax) {
                secondMax = n;
            }
        }
        return firstMax + secondMax;
    }

    /**
     * Summarize the two max numbers from the list using stream and functional
     * programming.
     */
    public static int findMaxSumWithStream(List<Integer> numbers) {
        return numbers.stream()
                .sorted(Comparator.reverseOrder())
                .limit(2)
                .mapToInt(Integer::intValue)
                .sum();
    }

    public static void main(String args[]) {
        List<Integer> numbers = Arrays.asList(1, 2, 1, 3, 5, 9, 7, 11, 13, 18);

        // unique number from list
        List<Integer> uniqueNumbers = findUniqueNumbers(numbers);
        System.out.println("Unique numbers: " + uniqueNumbers);
        uniqueNumbers = findUniqueNumbersWithStream(numbers);
        System.out.println("Unique numbers using stream: " + uniqueNumbers);

        // sum of max numbers from list
        int sumMax = findMaxSum(numbers);
        System.out.println("Sum of tow max numbers :  " + sumMax);
        sumMax = findMaxSumWithStream(numbers);
        System.out.println("Sum of tow max numbers using stream: " + sumMax);

    }
}

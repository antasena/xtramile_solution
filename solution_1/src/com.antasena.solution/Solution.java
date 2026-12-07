import java.util.*;

/**
 * Find unique numbers from the list.
 */
public static List<Integer> findUniqueNumbers(List<Integer> numbers) {
    // iterate and count the occurence of item from the list
    Map<Integer, Integer> counterMap = new HashMap<>();
    for(int n : numbers) {
        counterMap.put(n, counterMap.getOrDefault(n, 0) + 1);
    }
    
    // check for the unique occurence, counter only 1
    List<Integer> uniqueNumbers = new ArrayList<>();    
    for(Map.Entry<Integer, Integer> entry : counterMap.entrySet()) {
        if(entry.getValue() == 1) {
            uniqueNumbers.add(entry.getKey());
        }
    }
    return uniqueNumbers;
}

/**
 * Summarize the two max numbers from the list.
 */
public static int findMaxSum(List<Integer> numbers) {
    int firstMax = 0, secondMax = 0;
    for(int n : numbers) {
        if (n > firstMax) {
            secondMax = firstMax;
            firstMax = n;
        } else if (n > secondMax) {
            secondMax = n;
        }
    }
    return firstMax + secondMax;
}

public static void main(String args[]) {
    List numbers = Arrays.asList(1, 2, 1, 3, 5, 9, 7, 11);

    // unique number from list
    List uniqueNumbers = findUniqueNumbers(numbers);
    System.out.println("Unique numbers: " + uniqueNumbers);
    // sum of max numbers from list
    int sumMax = findMaxSum(numbers);
    System.out.println("Sum of tow max numbers :  " + sumMax);
}
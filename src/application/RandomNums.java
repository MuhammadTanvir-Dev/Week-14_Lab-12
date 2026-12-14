package application;

import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Hashtable;
import java.util.List;

public class RandomNums {

    public static List<Integer> generateLottoNumbers(int count, int min, int max) {
        // Added 0-100 range check per lab instructions
        if (count <= 0 || min < 0 || max > 100 || min > max || (max - min + 1) < count) {
            throw new IllegalArgumentException("Invalid parameters for lotto number generation (must be within 0-100).");
        }

        SecureRandom secureRandom = new SecureRandom();
        // Using Hashtable to store and enforce unique numbers
        Hashtable<Integer, Integer> numberTable = new Hashtable<>();

        while (numberTable.size() < count) {
            int randomNum = secureRandom.nextInt((max - min) + 1) + min;
            numberTable.put(randomNum, randomNum); // Duplicate keys are automatically ignored
        }

        // Convert Hashtable keys to a List and sort ascending
        List<Integer> selectedNumbers = new ArrayList<>(numberTable.keySet());
        Collections.sort(selectedNumbers);
        return selectedNumbers;
    }

    public static void main(String[] args) {
        int numberOfLottoNumbers = 6;
        int minNumber = 0;
        int maxNumber = 100;

        try {
            List<Integer> lottoNumbers = generateLottoNumbers(numberOfLottoNumbers, minNumber, maxNumber);
            System.out.println("Securely generated Lotto Numbers: " + lottoNumbers);
        } catch (IllegalArgumentException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}

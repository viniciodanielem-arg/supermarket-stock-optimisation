package uk.ac.stmarys.cps5001.supermarket.ui;

import java.util.Scanner;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;

public class ConsoleInput {

    private final Scanner scanner;

    public ConsoleInput(Scanner scanner) {
        this.scanner = scanner;
    }

    public String readString(String prompt) {

        while (true) {

            System.out.print(prompt);

            String input = scanner.nextLine().trim();

            if (!input.isEmpty()) {
                return input;
            }

            System.out.println("Input cannot be empty.");
        }
    }

    public int readInt(String prompt, int minimum, int maximum) {

        while (true) {

            String input = readString(prompt);

            try {

                int value = Integer.parseInt(input);

                if (value >= minimum && value <= maximum) {
                    return value;
                }

                System.out.println(
                        "Enter a number between "
                                + minimum + " and " + maximum + ".");

            } catch (NumberFormatException e) {

                System.out.println("Please enter a valid integer.");
            }
        }
    }

    public double readDouble(String prompt, double minimum) {

        while (true) {

            String input = readString(prompt);

            try {

                double value = Double.parseDouble(input);

                if (Double.isFinite(value) && value >= minimum) {
                    return value;
                }

                System.out.println(
                        "Enter a finite number greater than or equal to "
                                + minimum + ".");

            } catch (NumberFormatException e) {

                System.out.println("Please enter a valid number.");
            }
        }
    }

    public LocalDate readDate(String prompt) {

        while (true) {

            String input = readString(prompt);

            try {

                return LocalDate.parse(input);

            } catch (DateTimeParseException e) {

                System.out.println(
                        "Use the date format YYYY-MM-DD.");
            }
        }
    }

    public LocalDateTime readDateTime(String prompt) {

        while (true) {

            String input = readString(prompt);

            try {

                return LocalDateTime.parse(
                        input.replace(' ', 'T'));

            } catch (DateTimeParseException e) {

                System.out.println(
                        "Use the format YYYY-MM-DD HH:MM.");
            }
        }
    }

    public String readMatchingString(
            String prompt,
            String regex,
            String errorMessage) {

        while (true) {

            String value = readString(prompt);

            if (value.matches(regex)) {
                return value;
            }

            System.out.println(errorMessage);
        }
    }

    public String readMinimumLengthString(
            String prompt, int minimumLength) {

        while (true) {

            String value = readString(prompt);

            if (value.length() >= minimumLength) {
                return value;
            }

            System.out.println(
                    "Input must contain at least "
                            + minimumLength + " characters.");
        }
    }
}

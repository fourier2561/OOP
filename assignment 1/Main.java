import java.util.Scanner;
import java.util.InputMismatchException;

public class Main {

    static Scanner scanner = new Scanner(System.in);

    public static void main(String[] args) {

        LockerRoom room = task1();

        if (room != null) {
            task2(room);
            task3(room);
        }

        task4();
    }

    static LockerRoom task1() {

        try {
            int n = scanner.nextInt();

            LockerRoom room = new LockerRoom(n);

            for (int i = 0; i < n; i++) {
                int size = scanner.nextInt();
                room.addLocker(size);
            }

            for (int i = 0; i < room.getCount(); i++) {
                System.out.println(room.getLocker(i));
            }

            scanner.nextLine();

            return room;

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
            scanner.nextLine();
            return null;

        } catch (InputMismatchException e) {
            System.out.println("Error: invalid number");
            scanner.nextLine();
            return null;
        }
    }

    static void task2(LockerRoom room) {

        while (scanner.hasNextLine()) {

            String[] words = scanner.nextLine().trim().split("\\s+");

            try {

                if (words[0].equals("put") && words.length == 3) {

                    String name = words[1];
                    int size = Integer.parseInt(words[2]);

                    Student student = new Student(name, size);
                    Locker locker = room.put(student);

                    System.out.println(
                            name + " -> locker " + locker.getNumber()
                                    + " (" + locker.getSize() + " l)"
                    );

                } else if (words[0].equals("take") && words.length == 2) {

                    String name = words[1];
                    Locker locker = room.take(name);

                    System.out.println(
                            name + " took the bag from locker "
                                    + locker.getNumber()
                    );

                } else if (words[0].equals("status")) {

                    for (int i = 0; i < room.getCount(); i++) {
                        System.out.println(room.getLocker(i));
                    }

                    break;

                } else {
                    System.out.println("Error: invalid command");
                }

            } catch (NumberFormatException e) {
                System.out.println("Error: invalid bag size");

            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    static void task3(LockerRoom oldRoom) {

        // Новые пустые шкафчики тех же размеров
        LockerRoom room = new LockerRoom(oldRoom.getCount());

        for (int i = 0; i < oldRoom.getCount(); i++) {
            room.addLocker(oldRoom.getLocker(i).getSize());
        }

        while (scanner.hasNextLine()) {

            String[] words = scanner.nextLine().trim().split("\\s+");

            try {

                if (words[0].equals("put") && words.length == 3) {

                    String name = words[1];
                    int size = Integer.parseInt(words[2]);

                    Student student = new Student(name, size);
                    Locker locker = room.put(student);

                    System.out.println(
                            name + " -> locker " + locker.getNumber()
                                    + " (" + locker.getSize() + " l)"
                    );

                } else if (words[0].equals("where") && words.length == 2) {

                    String name = words[1];
                    Locker locker = room.find(name);

                    System.out.println(name + ": locker " + locker.getNumber());

                } else if (words[0].equals("report")) {

                    report(room);
                    break;

                } else {
                    System.out.println("Error: invalid command");
                }

            } catch (NumberFormatException e) {
                System.out.println("Error: invalid bag size");

            } catch (IllegalArgumentException e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
    }

    static void report(LockerRoom room) {

        for (int i = 0; i < room.getCount(); i++) {

            Locker locker = room.getLocker(i);

            if (locker.isFree()) {
                System.out.println(locker);
            } else {
                System.out.println(
                        locker + ", empty " + locker.getEmptySpace() + " l"
                );
            }
        }

        System.out.println(
                "Occupied lockers: " + room.getOccupiedCount()
                        + " of " + room.getCount()
        );

        System.out.println("Free volume: " + room.getFreeVolume() + " l");

        System.out.println(
                "Occupied volume: " + room.getOccupiedVolume()
                        + " l (bags " + room.getBagsVolume()
                        + " l, empty "
                        + (room.getOccupiedVolume() - room.getBagsVolume())
                        + " l)"
        );
    }

    static void task4() {

        // Читаем barcode (6 цифр)
        String barcode = "";

        while (barcode.isEmpty() && scanner.hasNextLine()) {
            barcode = scanner.nextLine().trim();
        }

        if (!barcode.matches("[0-9]{6}")) {
            System.out.println("Error: barcode must have 6 digits");
            return;
        }

        LockerRoom room = new LockerRoom(6);
        int[] sizes = {10, 20, 20, 30, 50, 80};

        for (int i = 0; i < sizes.length; i++) {
            room.addLocker(sizes[i]);
        }

        // S1 ... S6
        for (int i = 0; i < 6; i++) {
            int digit = barcode.charAt(i) - '0';
            putBag(room, "S" + (i + 1), (digit + 1) * 5);
        }

        takeBag(room, "S2");
        takeBag(room, "S5");

        putBag(room, "S7", 40);
        putBag(room, "S8", 15);

        report(room);
    }

    static void putBag(LockerRoom room, String name, int size) {

        try {
            Locker locker = room.put(new Student(name, size));

            System.out.println(
                    name + " -> locker " + locker.getNumber()
                            + " (" + locker.getSize() + " l)"
            );

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    static void takeBag(LockerRoom room, String name) {

        try {
            Locker locker = room.take(name);

            System.out.println(
                    name + " took the bag from locker " + locker.getNumber()
            );

        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }
}


class Locker {

    private int number;
    private int size;
    private Student owner;

    public Locker(int number, int size) {

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "a locker size must be 1-100"
            );
        }

        if (number < 1) {
            throw new IllegalArgumentException(
                    "invalid locker number"
            );
        }

        this.number = number;
        this.size = size;
        this.owner = null;
    }

    public boolean isFree() {
        return owner == null;
    }

    public void put(Student student) {

        if (!isFree()) {
            throw new IllegalArgumentException("locker is occupied");
        }

        if (student.getBagSize() > size) {
            throw new IllegalArgumentException("bag is too large");
        }

        owner = student;
    }

    public Student take() {

        if (isFree()) {
            throw new IllegalArgumentException("locker is empty");
        }

        Student student = owner;
        owner = null;

        return student;
    }

    public int getEmptySpace() {

        if (isFree()) {
            return size;
        }

        return size - owner.getBagSize();
    }

    public int getNumber() {
        return number;
    }

    public int getSize() {
        return size;
    }

    public Student getOwner() {
        return owner;
    }

    public String toString() {

        String info = "Locker " + number + " (" + size + " l): ";

        if (isFree()) {
            return info + "free";
        }

        return info + owner.getName()
                + ", bag " + owner.getBagSize() + " l";
    }
}


class Student {

    private String name;
    private int bagSize;

    public Student(String name, int bagSize) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("invalid student name");
        }

        this.name = name;
        setBagSize(bagSize);
    }

    public void setBagSize(int size) {

        if (size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "a bag must have 1-100 l"
            );
        }

        this.bagSize = size;
    }

    public String getName() {
        return name;
    }

    public int getBagSize() {
        return bagSize;
    }
}


class LockerRoom {

    private Locker[] lockers;
    private int count;

    public LockerRoom(int capacity) {

        if (capacity < 1) {
            throw new IllegalArgumentException("invalid capacity");
        }

        lockers = new Locker[capacity];
        count = 0;
    }

    public void addLocker(int size) {

        if (count >= lockers.length) {
            throw new IllegalArgumentException("locker room is full");
        }

        lockers[count] = new Locker(count + 1, size);
        count++;
    }

    public Locker put(Student student) {

        // Проверяем, есть ли уже шкафчик у студента
        for (int i = 0; i < count; i++) {

            if (!lockers[i].isFree()
                    && lockers[i].getOwner().getName().equals(student.getName())) {

                throw new IllegalArgumentException(
                        student.getName() + " already has a locker"
                );
            }
        }

        // Ищем самый маленький подходящий шкафчик
        Locker best = null;

        for (int i = 0; i < count; i++) {

            Locker current = lockers[i];

            if (current.isFree()
                    && current.getSize() >= student.getBagSize()) {

                if (best == null || current.getSize() < best.getSize()) {
                    best = current;
                }
            }
        }

        if (best == null) {
            throw new IllegalArgumentException(
                    "no free locker for " + student.getName()
            );
        }

        best.put(student);

        return best;
    }

    public Locker find(String name) {

        for (int i = 0; i < count; i++) {

            if (!lockers[i].isFree()
                    && lockers[i].getOwner().getName().equals(name)) {

                return lockers[i];
            }
        }

        throw new IllegalArgumentException(name + " has no locker");
    }

    public Locker take(String name) {

        Locker locker = find(name);
        locker.take();

        return locker;
    }

    public int getOccupiedCount() {

        int occupied = 0;

        for (int i = 0; i < count; i++) {
            if (!lockers[i].isFree()) {
                occupied++;
            }
        }

        return occupied;
    }

    public int getFreeVolume() {

        int volume = 0;

        for (int i = 0; i < count; i++) {
            if (lockers[i].isFree()) {
                volume += lockers[i].getSize();
            }
        }

        return volume;
    }

    public int getOccupiedVolume() {

        int volume = 0;

        for (int i = 0; i < count; i++) {
            if (!lockers[i].isFree()) {
                volume += lockers[i].getSize();
            }
        }

        return volume;
    }

    public int getBagsVolume() {

        int volume = 0;

        for (int i = 0; i < count; i++) {
            if (!lockers[i].isFree()) {
                volume += lockers[i].getOwner().getBagSize();
            }
        }

        return volume;
    }

    public int getCount() {
        return count;
    }

    public Locker getLocker(int index) {
        return lockers[index];
    }
}
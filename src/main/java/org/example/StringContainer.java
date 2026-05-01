package org.example;

import java.io.*;
import java.time.LocalDateTime;
import java.util.Objects;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

public class StringContainer {
    private String regex;
    private boolean duplicateNotAllowed = false;
    private ContainedString containedString = null;

    public ContainedString getContainedString() {
        return containedString;
    }

    public void setContainedString(ContainedString containedString) {
        this.containedString = containedString;
    }

    public StringContainer(String regex) {
        this.regex = regex;
    }

    public StringContainer(String regex, boolean duplicateNotAllowed) {
        this.regex = regex;
        this.duplicateNotAllowed = duplicateNotAllowed;
    }

    public void add(String string) {
        Pattern pattern = Pattern.compile(regex);
        Matcher matcher = pattern.matcher(string);

        if (!matcher.matches()) {
            throw new InvalidStringContainerPatternException("Bad pattern");
        }

        if (duplicateNotAllowed) {
            for (int i = 0; i < size(); i++) {
                if (Objects.equals(get(i), string)) {
                    throw new DuplicatedElementException("Duplicated Element!");
                }
            }
        }

        if (containedString == null) {
            containedString = new ContainedString(string);
            containedString.setDateTime(LocalDateTime.now());
            return;
        }
        ContainedString actual = containedString;
        while (actual.getLink() != null) {
            actual = actual.getLink();
        }
        actual.setLink(new ContainedString(string));
        actual.getLink().setDateTime(LocalDateTime.now());
    }

    public int size() {
        int size = 0;
        ContainedString actual = containedString;
        while (actual != null) {
            size++;
            actual = actual.getLink();
        }
        return size;
    }

    public String get(int index) {
        ContainedString actual = containedString;
        int i = 0;
        while (actual != null) {
            if (i == index) {
                return actual.getTekst();
            }
            actual = actual.getLink();
            i++;
        }
        return null;
    }

    public void remove(String string) {
        if (Objects.equals(containedString.getTekst(), string)) {
            containedString = containedString.getLink();
        }
        ContainedString last = containedString;
        ContainedString actual = containedString.getLink();

        while (actual != null) {
            if (Objects.equals(actual.getTekst(), string)) {
                last.setLink(actual.getLink());
                actual = last.getLink();
            } else {
                last = actual;
                actual = last.getLink();
            }
        }
    }

    public void remove(int index) {
        ContainedString actual = containedString;
        if (index == 0) {
            containedString = containedString.getLink();
        }
        int i = 0;
        while (actual != null) {
            if (i < (index - 1)) {
                actual = actual.getLink();
            }
            if (i == (index - 1)) {
                actual.setLink(actual.getLink().getLink());
            }
            i++;
        }
    }

    public StringContainer getDataBetween(LocalDateTime dateFrom, LocalDateTime dateTo) {
        ContainedString actual = containedString;
        StringContainer newContainer = new StringContainer(regex);
        while (actual != null) {

            if ((dateFrom == null) && (dateTo == null)) {
                newContainer.add(actual.getTekst());
            } else if ((dateTo == null) && (actual.getDateTime().isAfter(dateFrom))) {
                newContainer.add(actual.getTekst());
            } else if ((actual.getDateTime().isBefore(dateTo)) && (dateFrom == null)) {
                newContainer.add(actual.getTekst());
            } else if ((actual.getDateTime().isBefore(dateTo)) && (actual.getDateTime().isAfter(dateFrom))) {
                newContainer.add(actual.getTekst());
            }

            actual = actual.getLink();
        }
        return newContainer;
    }

    public void storeToFile(String plik) {
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(plik))) {
            ContainedString actual = containedString;
            writer.write(regex);
            writer.newLine();
            while (actual != null) {
                writer.write(actual.getTekst() + " " + actual.getDateTime());
                writer.newLine();
                actual = actual.getLink();
            }
        } catch (IOException e) {
            System.out.println("IO exception");
            ;
        }
    }

    public static StringContainer fromFile(String plik) {
        StringContainer fromSave = null;
        try (BufferedReader reader = new BufferedReader(new FileReader(plik))) {
            String line;
            String regex = null;
            while ((line = reader.readLine()) != null) {
                if (regex == null) {
                    regex = line;
                    fromSave = new StringContainer(regex);
                } else {
                    Pattern pattern = Pattern.compile("^(\\d{2}-\\d{3})\\s(\\d{4})-(\\d{2})-(\\d{2})T(\\d{2}):(\\d{2}):(\\d{2})");
                    Matcher matcher = pattern.matcher(line);
                    if (matcher.find()) {
                        String postal = matcher.group(1).trim();
                        LocalDateTime time = LocalDateTime.of(Integer.parseInt(matcher.group(2).trim()), Integer.parseInt(matcher.group(3).trim()), Integer.parseInt(matcher.group(3).trim()), Integer.parseInt(matcher.group(4).trim()), Integer.parseInt(matcher.group(5).trim()), Integer.parseInt(matcher.group(6).trim()), Integer.parseInt(matcher.group(7).trim()));
                        if (fromSave.getContainedString() == null) {
                            fromSave.setContainedString(new ContainedString(postal));
                            fromSave.getContainedString().setDateTime(time);
                        } else {
                            ContainedString actual = fromSave.getContainedString();
                            while (actual.getLink() != null) {
                                actual = actual.getLink();
                            }
                            actual.setLink(new ContainedString(postal));
                            actual.getLink().setDateTime(time);
                        }
                    }
                }
            }
        } catch (IOException e) {
            System.out.println("IO Exception");
        }
        return fromSave;
    }
}


//{}
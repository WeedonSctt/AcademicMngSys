package org.institution.app.repository.csv;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import org.institution.app.model.Registration;
import org.institution.app.repository.RegistrationRepository;
import org.institution.app.util.FileManager;
import org.institution.app.serializer.registration.RegistrationSerializer;

public class CsvRegistrationRepository implements RegistrationRepository {
    private ArrayList<Registration> registrations = new  ArrayList<>();
    private FileManager reader = new FileManager();
    private FileManager writer = new FileManager();
    private static final int FIELDS = 3;

    @Override
    public void newRegistration(Registration r) {
        registrations.add(r);
    }

    @Override
    public Registration getRegistration(int stID, int cID) {
        for (Registration r : registrations) {
            if (r.getStudentId() == stID && r.getCourseId() == cID) {
                return r;
            }

        }
        return null;
    }

    @Override
    public ArrayList<Double> getStudentGrades(int id) {
        ArrayList<Double> grades = new ArrayList<>();

        for (Registration r : registrations) {
            if (r.getStudentId() == id) {
                grades.add(r.getGrade());
            }
        }
        
        return grades;
    }

    @Override
    public void deleteRegistration(Registration r) {
        registrations.remove(r);
    }

    @Override
    public void deleteRegistrations(ArrayList<Registration> regs) {
        for (int i = regs.size()-1; i >= 0; i--) {
            Registration r = regs.get(i);

            registrations.remove(r);
        }
    }

    @Override
    public boolean save(RegistrationSerializer serializer) {
        String data = serializer.export(registrations);

        try {
            if (writer.writeToFile("csv/registrations.csv", data) != null) return false;
        } catch (IOException e) {
            return false;
        }
        
        return true;
    }

    @Override
    public boolean load() {
        String rawData;
        
        try {
            rawData = reader.readFromFile("csv/registrations.csv");
        } catch (FileNotFoundException e) {
            return false;
        }
        
        char[] chars = rawData.toCharArray();
        int commas = 0;

        boolean insideQuotes = false;
        boolean completedField = false;
        boolean completedRecord = false;
        boolean previousCharEscapes = false;

        ArrayList<String> registrationCsvRecord = new ArrayList<>();
        StringBuilder registrationField = new StringBuilder();

        for (int j = 0; j < chars.length; j++) {
            
            char c = chars[j];
            
            if (c == ',') {
                if (!insideQuotes) {
                    commas += 1;
                    completedField = true;
                } else {
                    registrationField.append(',');
                }
            } else if (c == '\n' && commas == (FIELDS-1) && !insideQuotes) {
                completedField = true;
                completedRecord = true;
            } else if (c == '\"') {
                // last char of the array is '\"'
                if (j == (chars.length-1)) {
                    insideQuotes = false;
                    completedField = true;
                    completedRecord = true;
                }

                // escaped D quotes
                else if (insideQuotes) {
                    if (!previousCharEscapes) {
                        // first escaping D
                        if (chars[j+1] == '\"') {
                            previousCharEscapes = true;
                            registrationField.append('\"');
                        }
                        // ending field D quote
                        else {
                            insideQuotes = false;
                        }
                    }
                    // second escaping D quote
                    else {
                        previousCharEscapes = false;
                    }

                }
                // begining field D quote
                else {
                    insideQuotes = true;

                }
            } else {
                if (commas == (FIELDS-1) && j == (chars.length-1)) {
                    completedField = true;
                    completedRecord = true;
                }
                registrationField.append(c);
            }
            
            if (completedField) {
                registrationCsvRecord.add(registrationField.toString());
                registrationField.setLength(0);
                completedField = false;
            }

            if (completedRecord) {
                completedRecord = false;
                parseRegistration(registrationCsvRecord);
                registrationCsvRecord.clear();
                commas = 0;
            }
    
        }

        return true;
    }
    
    private void parseRegistration(ArrayList<String> registrationData) {
        registrations.add(new Registration(
            Integer.parseInt(registrationData.get(0)),
            Integer.parseInt(registrationData.get(1)),
            Double.parseDouble(registrationData.get(2))
        ));
    }

    
    // Getter
    @Override
    public ArrayList<Registration> getRegistrations() { return registrations; }

}

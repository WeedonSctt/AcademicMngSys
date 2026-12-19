package org.institution.app.repository.csv;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import org.institution.app.repository.StudentRepository;
import org.institution.app.model.Student;
import org.institution.app.util.FileManager;
import org.institution.app.serializer.student.StudentSerializer;

public class CsvStudentRepository implements StudentRepository {
    private ArrayList<Student> students = new ArrayList<>();
    private FileManager reader = new FileManager();
    private FileManager writer = new FileManager();
    private int lastID;
    private static final int FIELDS = 6;

    public CsvStudentRepository() {
        this.lastID = 0;
    }

    @Override
    public void newStudent(Student s) {
        students.add(s);
        this.lastID += 1;
    }

    @Override
    public ArrayList<Student> getStudentsByName(String name) {
        ArrayList<Student> _students = new ArrayList<>();

        for (Student s : students) {
            if (s.getName().equals(name)) {
                _students.add(s);
            }
                
        }

        return _students;
    }

    @Override
    public Student getStudentByID(int id) {
        for (Student s : students) {
            if (s.getId() == id) {
                return s;
            }
        }

        return null;
    }

    @Override
    public Student getStudentByEmail(String email) {
        for (Student s : students) {
            if (s.getEmail().equals(email)){
                return s;
            }
        }

        return null;
    }

    @Override
    public void deleteStudent(Student s) {
        students.remove(s);
    }

    @Override
    public boolean save(StudentSerializer serializer) {
        String data = serializer.export(students);

        try {
            if (writer.writeToFile("csv/students.csv", data) != null) return false;
        } catch (IOException e) {
            return false;
        }

        return true;
    }

    @Override
    public boolean load() {
        String rawData;
        
        try {
            rawData = reader.readFromFile("csv/students.csv");
        } catch (FileNotFoundException e) {
            return false;
        }
        
        char[] chars = rawData.toCharArray();
        int commas = 0;

        boolean insideQuotes = false;
        boolean completedField = false;
        boolean completedRecord = false;
        boolean previousCharEscapes = false;

        ArrayList<String> studentCsvRecord = new ArrayList<>();
        StringBuilder studentField = new StringBuilder();

        for (int j = 0; j < chars.length; j++) {
            
            char c = chars[j];
            
            if (c == ',') {
                if (!insideQuotes) {
                    commas += 1;
                    completedField = true;
                } else {
                    studentField.append(',');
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
                            studentField.append('\"');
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
                studentField.append(c);
            }
            
            if (completedField) {
                studentCsvRecord.add(studentField.toString());
                studentField.setLength(0);
                completedField = false;
            }

            if (completedRecord) {
                completedRecord = false;
                parseStudent(studentCsvRecord);
                studentCsvRecord.clear();
                commas = 0;
            }
    
        }
        
        int lastID = 0;
        for (Student s : students) {
            int studentID = s.getId();

            if (studentID > lastID) {
                lastID = studentID;
            }
        }

        this.lastID = lastID;

        return true;
    }

    private void parseStudent(ArrayList<String> studentData) {
        
        
        students.add(new Student(
            Integer.parseInt(studentData.get(0)),
            studentData.get(1),
            Integer.parseInt(studentData.get(2)),
            studentData.get(3),
            Double.parseDouble(studentData.get(4)),
            Boolean.parseBoolean(studentData.get(5))
        ));
        
    }

    // Getters
    @Override
    public int getLastID() { return lastID; }

    @Override
    public ArrayList<Student> getStudents() { return students; }

}

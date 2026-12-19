package org.institution.app.repository.csv;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import org.institution.app.repository.TeacherRepository;
import org.institution.app.model.Teacher;
import org.institution.app.util.FileManager;
import org.institution.app.serializer.teacher.TeacherSerializer;;

public class CsvTeacherRepository implements TeacherRepository {
    private ArrayList<Teacher> teachers = new ArrayList<>();
    private FileManager reader = new FileManager();
    private FileManager writer = new FileManager();
    private static final int FIELDS = 4;
    
    int lastID;

    public CsvTeacherRepository() {
        this.lastID = 0;
    }

    @Override
    public void newTeacher(Teacher t) {
        teachers.add(t);
        this.lastID += 1;
        return;
    }

    @Override
    public ArrayList<Teacher> getTeachers() {
        return teachers;
    }

    @Override
    public Teacher getTeacherByID(int id) {
        for (Teacher t : teachers) {
            if (t.getID() == id) {
                return t;
            }
        }

        return null;
    }
    
    @Override
    public Teacher getTeacherByName(String name) {
        for (Teacher t : teachers) {
            if (t.getName().equals(name)) {
                return t;
            }
        }

        return null;
    }
    
    @Override
    public int getLastID() { return lastID; }

    @Override
    public void deleteTeacher(Teacher t) {        
        teachers.remove(t);
    }

    @Override
    public boolean save(TeacherSerializer serializer) {
        String data = serializer.export(teachers);

        try {
            if (writer.writeToFile("csv/teachers.csv", data) != null) return false;
        } catch (IOException e) {
            return false;
        }
        
        return true;
    }

    @Override
    public boolean load() {
        String rawData;
        
        try {
            rawData = reader.readFromFile("csv/teachers.csv");
        } catch (FileNotFoundException e) {
            return false;
        }
        
        char[] chars = rawData.toCharArray();
        int commas = 0;

        boolean insideQuotes = false;
        boolean completedField = false;
        boolean completedRecord = false;
        boolean previousCharEscapes = false;

        ArrayList<String> teacherCsvRecord = new ArrayList<>();
        StringBuilder teacherField = new StringBuilder();

        for (int j = 0; j < chars.length; j++) {
            
            char c = chars[j];
            
            if (c == ',') {
                if (!insideQuotes) {
                    commas += 1;
                    completedField = true;
                } else {
                    teacherField.append(',');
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
                            teacherField.append('\"');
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
                teacherField.append(c);
            }
            
            if (completedField) {
                teacherCsvRecord.add(teacherField.toString());
                teacherField.setLength(0);
                completedField = false;
            }

            if (completedRecord) {
                completedRecord = false;
                parseTeacher(teacherCsvRecord);
                teacherCsvRecord.clear();
                commas = 0;
            }
    
        }
        
        int lastID = 0;
        for (Teacher t : teachers) {
            int teacherID = t.getID();

            if (teacherID > lastID) {
                lastID = teacherID;
            }
        }

        this.lastID = lastID;

        return true;
    }

    private void parseTeacher(ArrayList<String> teacherData) {

        teachers.add(new Teacher(
            Integer.parseInt(teacherData.get(0)),
            teacherData.get(1),
            teacherData.get(2),
            teacherData.get(3)
        ));

    }

}

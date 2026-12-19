package org.institution.app.repository.csv;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;
import org.institution.app.model.Course;
import org.institution.app.repository.CourseRepository;
import org.institution.app.util.FileManager;
import org.institution.app.serializer.course.CourseSerializer;

public class CsvCourseRepository implements CourseRepository {
    private ArrayList<Course> courses = new ArrayList<>();
    private int lastID;
    private FileManager reader = new FileManager();
    private FileManager writer = new FileManager();
    private static final int FIELDS = 5;

    public CsvCourseRepository() {
        this.lastID = 0;
    }

    @Override
    public ArrayList<Course> getCourses() {
        return courses;
    }

    @Override
    public int getLastID() { return lastID; }

    @Override
    public void newCourse(Course c) {
        courses.add(c);
        this.lastID += 1;
        return;
    }

    @Override
    public Course getCourseByID(int id) {
        for (Course c : courses) {
            if (c.getId() == id) {
                return c;
            }
        }

        return null;
    }

    @Override
    public Course getCourseByName(String name) {
        for (Course c : courses) {
            if (c.getName().equals(name)) {
                return c;
            }
        }

        return null;
    }

    @Override
    public void deleteCourse(Course c) {
        courses.remove(c);
    }

    @Override
    public boolean save(CourseSerializer serializer) {
        String data = serializer.export(courses);

        try {
            if (writer.writeToFile("csv/courses.csv", data) != null) return false;
        } catch (IOException e) {
            return false;
        }

        return true;
    }

    @Override
    public boolean load() {
        String rawData;
        
        try {
            rawData = reader.readFromFile("csv/courses.csv");
        } catch (FileNotFoundException e) {
            return false;
        }
        
        char[] chars = rawData.toCharArray();
        int commas = 0;

        boolean insideQuotes = false;
        boolean completedField = false;
        boolean completedRecord = false;
        boolean previousCharEscapes = false;

        ArrayList<String> courseCsvRecord = new ArrayList<>();
        StringBuilder courseField = new StringBuilder();

        for (int j = 0; j < chars.length; j++) {
            
            char c = chars[j];
            
            if (c == ',') {
                if (!insideQuotes) {
                    commas += 1;
                    completedField = true;
                } else {
                    courseField.append(',');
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
                            courseField.append('\"');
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
                courseField.append(c);
            }
            
            if (completedField) {
                courseCsvRecord.add(courseField.toString());
                courseField.setLength(0);
                completedField = false;
            }

            if (completedRecord) {
                completedRecord = false;
                parseCourse(courseCsvRecord);
                courseCsvRecord.clear();
                commas = 0;
            }
    
        }

        int lastID = 0;
        for (Course c : courses) {
            int courseID = c.getId();

            if (courseID > lastID) {
                lastID = courseID;
            }
        }

        this.lastID = lastID;

        return true;
    }

    private void parseCourse(ArrayList<String> courseData) {
        courses.add(new Course(
            Integer.parseInt(courseData.get(0)),
            courseData.get(1),
            courseData.get(2),
            Integer.parseInt(courseData.get(3)),
            Integer.parseInt(courseData.get(4))
        ));
    }

}

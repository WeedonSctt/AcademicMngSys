package org.institution.app.serializer.course.impl;

import org.institution.app.serializer.course.CourseSerializer;
import org.institution.app.model.Course;
import java.util.ArrayList;
import java.util.List;

public class CsvCourseSerializer implements CourseSerializer {
    @Override
    public String export(List<Course> courses) {
        StringBuilder csv = new StringBuilder();

        for (Course c : courses) {
            objectToCsv(csv, c);
            csv.append("\n");
        }

        return csv.toString();
    }

    @Override
    public String getExtension() { return "csv"; }

    private static void objectToCsv(StringBuilder csv, Course c) {
        csv.append(c.getId());
        csv.append(",");
        csv.append(prepareString(c.getName()));
        csv.append(",");
        csv.append(prepareString(c.getDescription()));
        csv.append(",");
        csv.append(c.getMaximumStudents());
        csv.append(",");
        csv.append(c.getTeacherId());
    }

    private static String prepareString(String str) {
        StringBuilder string = new StringBuilder();
        ArrayList<Integer> quotesPos = new ArrayList<>();
        
        boolean doubleQuotes = false;
        boolean comma = false;
        boolean lineBreak = false;
        
        for (int i = 0; i< str.length(); i++) {
            char c = str.charAt(i);
            
            switch (c) {
                case ',': {
                    if (!comma) comma = true;
                    continue;
                } case '\n': {
                    if (!lineBreak) lineBreak = true;
                    continue;
                } case '"': {
                    if (!doubleQuotes) { doubleQuotes = true; }
                    quotesPos.add(i);
                    continue;
                }
            }
        }

        if (doubleQuotes) {
            string.append("\"");
            string.append(str);

            for (int index = 0; index < quotesPos.size(); index++) {
                int pos = quotesPos.get(index) + (index+1);

                string.insert(pos, "\"");
            }

            string.append("\"");
        } else if (comma || lineBreak) {
            string.append("\"");
            string.append(str);
            string.append("\"");
        } else {
            string.append(str);
        }
    
        return string.toString();
    }
}

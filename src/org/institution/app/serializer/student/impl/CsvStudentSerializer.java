package org.institution.app.serializer.student.impl;

import org.institution.app.serializer.student.StudentSerializer;
import org.institution.app.model.Student;
import java.util.ArrayList;
import java.util.List;

public class CsvStudentSerializer implements StudentSerializer {
    @Override
    public String export(List<Student> students) {
        StringBuilder csv = new StringBuilder();

        for (Student s : students) {
            objectToCsv(csv, s);
            csv.append("\n");
        }

        return csv.toString();
    }

    private static void objectToCsv(StringBuilder csv, Student s) {
        csv.append(s.getId());
        csv.append(",");
        csv.append(prepareString(s.getName()));
        csv.append(",");
        csv.append(s.getAge());
        csv.append(",");
        csv.append(prepareString(s.getEmail()));
        csv.append(",");
        csv.append(s.getAverageGrade());
        csv.append(",");
        csv.append(s.isActive());
    }

    @Override
    public String getExtension() { return "csv"; }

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

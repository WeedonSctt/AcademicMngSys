package org.institution.app.serializer.teacher.impl;

import org.institution.app.serializer.teacher.TeacherSerializer;
import org.institution.app.model.Teacher;
import java.util.ArrayList;
import java.util.List;

public class CsvTeacherSerializer implements TeacherSerializer {
    @Override
    public String export(List<Teacher> teachers) {
        StringBuilder csv = new StringBuilder();

        for (Teacher t : teachers) {
            objectToCsv(csv, t);
            csv.append("\n");
        }

        return csv.toString();
    }

    public String getExtension() { return "csv"; }

    private static void objectToCsv(StringBuilder csv, Teacher t) {
        csv.append(t.getID());
        csv.append(",");
        csv.append(prepareString(t.getName()));
        csv.append(",");
        csv.append(prepareString(t.getDepartment()));
        csv.append(",");
        csv.append(prepareString(t.getEmail()));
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

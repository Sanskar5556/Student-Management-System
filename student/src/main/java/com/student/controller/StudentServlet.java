
package com.student.controller;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.BufferedReader;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import javax.servlet.ServletException;
import javax.servlet.annotation.WebServlet;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;

import com.student.model.Student;
import com.student.service.StudentService;

@WebServlet("/api/students/*")
public class StudentServlet extends HttpServlet {

    private StudentService studentService = new StudentService();

    @Override
    public void init() throws ServletException {
        System.out.println("STUDENT SERVLET LOADED");
    }


    private String escapeJson(String value) {

        if (value == null) {
            return "";
        }

        return value.replace("\\", "\\\\")
                    .replace("\"", "\\\"")
                    .replace("\n", "\\n")
                    .replace("\r", "\\r")
                    .replace("\t", "\\t");
    }
    

    @Override
    protected void doGet(HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        List<Student> students = studentService.getAllStudents();

        PrintWriter out = response.getWriter();

        out.print("[");

        for (int i = 0; i < students.size(); i++) {

            Student student = students.get(i);

            out.print("{");
            out.print("\"studentId\":" + student.getStudentId() + ",");
            out.print("\"firstName\":\"" + escapeJson(student.getFirstName()) + "\",");
            out.print("\"lastName\":\"" + escapeJson(student.getLastName()) + "\",");
            out.print("\"email\":\"" + escapeJson(student.getEmail()) + "\",");
            out.print("\"phone\":\"" + escapeJson(student.getPhone()) + "\",");
            out.print("\"course\":\"" + escapeJson(student.getCourse()) + "\",");
            out.print("\"academicYear\":" + student.getAcademicYear());
            out.print("}");

            if (i < students.size() - 1) {
                out.print(",");
            }
        }

        out.print("]");
        out.flush();
    }


    @Override
    protected void doPost(HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {

        System.out.println("POST METHOD CALLED");
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        BufferedReader reader = request.getReader();

        StringBuilder json = new StringBuilder();
        String line;

        while ((line = reader.readLine()) != null) {
            json.append(line);
        }

        String requestData = json.toString();

        Pattern pattern = Pattern.compile(
            "\"(\\w+)\"\\s*:\\s*\"([^\"]*)\"|\"(\\w+)\"\\s*:\\s*(\\d+)"
        );

        Matcher matcher = pattern.matcher(requestData);

        String firstName = "";
        String lastName = "";
        String email = "";
        String phone = "";
        String course = "";
        int academicYear = 0;

        while (matcher.find()) {

            String key = matcher.group(1) != null
                    ? matcher.group(1) : matcher.group(3);

            String value = matcher.group(2) != null
                    ? matcher.group(2) : matcher.group(4);

            switch (key) {

                case "firstName":
                    firstName = value;
                    break;

                case "lastName":
                    lastName = value;
                    break;

                case "email":
                    email = value;
                    break;

                case "phone":
                    phone = value;
                    break;

                case "course":
                    course = value;
                    break;

                case "academicYear":
                    try {
                        academicYear = Integer.parseInt(value);
                    } catch (NumberFormatException e) {

                        response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

                        PrintWriter out = response.getWriter();
                        out.print("{\"message\":\"Academic year must be a number\"}");
                        out.flush();

                        return;
                    }
                    break;
            }
        }

        if (academicYear < 1 || academicYear > 4) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            PrintWriter out = response.getWriter();
            out.print("{\"message\":\"Academic year must be between 1 and 4\"}");
            out.flush();

            return;
        }

        if (firstName.isEmpty() || lastName.isEmpty()
                || email.isEmpty() || course.isEmpty()
                || academicYear < 1 || academicYear > 4) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            PrintWriter out = response.getWriter();
            out.print("{\"message\":\"Please enter valid student details\"}");
            out.flush();

            return;
        }

        Student student = new Student();

        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setEmail(email);
        student.setPhone(phone);
        student.setCourse(course);
        student.setAcademicYear(academicYear);

        boolean result = studentService.addStudent(student);

        PrintWriter out = response.getWriter();

        if (result) {
            response.setStatus(HttpServletResponse.SC_CREATED);
            out.print("{\"message\":\"Student added successfully\"}");
        } else {
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            out.print("{\"message\":\"Unable to add student\"}");
        }

        out.flush();
    }

    @Override
    protected void doPut(HttpServletRequest request, 
        HttpServletResponse response) throws ServletException, IOException{
        
        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        String pathInfo = request.getPathInfo();

        if (pathInfo == null || !pathInfo.matches("/[1-9]\\d*")) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().print("{\"message\":\"Invalid student ID\"}");
            return;
        }

        int studentId;

        try {
            studentId = Integer.parseInt(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().print("{\"message\":\"Invalid student ID\"}");
            return;
        }

        BufferedReader reader = request.getReader();

        StringBuilder json = new StringBuilder();
        String line;

        while((line = reader.readLine())!=null){
            json.append(line);
        }

        String requestData = json.toString();

        Pattern pattern = Pattern.compile(
            "\"(\\w+)\"\\s*:\\s*\"([^\"]*)\"|\"(\\w+)\"\\s*:\\s*(\\d+)"
        );

        Matcher matcher = pattern.matcher(requestData);

        String firstName = "";
        String lastName = "";
        String email = "";
        String phone = "";
        String course = "";
        int academicYear = 0;

        while(matcher.find()){
            String key = matcher.group(1)!=null
                    ?matcher.group(1) : matcher.group(3);

            String value = matcher.group(2)!=null
                    ?matcher.group(2) : matcher.group(4);

            switch(key){
                case "firstName":
                    firstName = value;
                    break;

                case "lastName":
                    lastName = value;
                    break;

                case "email":
                    email = value;
                    break;

                case "phone":
                    phone = value;
                    break;

                case "course":
                course = value;
                break;

                case "academicYear":
                    academicYear = Integer.parseInt(value);
                    break;
            }
        }

        if (firstName.isEmpty() || lastName.isEmpty()
                || email.isEmpty() || course.isEmpty()
                || academicYear < 1 || academicYear > 4) {

            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);

            PrintWriter out = response.getWriter();
            out.print("{\"message\":\"Please enter valid student details\"}");
            out.flush();

            return;
        }

        Student student = new Student();

        student.setStudentId(studentId);
        student.setFirstName(firstName);
        student.setLastName(lastName);
        student.setEmail(email);
        student.setPhone(phone);
        student.setCourse(course);
        student.setAcademicYear(academicYear);

        boolean result = studentService.updateStudent(student);
        
        PrintWriter out = response.getWriter();

        if(result){
            response.setStatus(HttpServletResponse.SC_OK);
            out.print("{\"message\":\"Student updated successfully\"}");
        }
        else{
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print("{\"message\":\"Student not found or update failed\"}");
        }

        out.flush();
    }

    
    @Override
    protected void doDelete(HttpServletRequest request,
            HttpServletResponse response) throws ServletException, IOException {

        response.setContentType("application/json");
        response.setCharacterEncoding("UTF-8");

        PrintWriter out = response.getWriter();

        
        String pathInfo = request.getPathInfo();

        System.out.println("DELETE PATH: " + pathInfo);

        if (pathInfo == null || !pathInfo.matches("/[1-9]\\d*")) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            out.print("{\"message\":\"Invalid student ID\"}");
            return;
        }

        int studentId;

        try {
            studentId = Integer.parseInt(pathInfo.substring(1));
        } catch (NumberFormatException e) {
            response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
            response.getWriter().print("{\"message\":\"Invalid student ID\"}");
            return;
        }

        System.out.println("STUDENT ID: " + studentId);

        boolean result = studentService.deleteStudent(studentId);

        if (result) {
            response.setStatus(HttpServletResponse.SC_OK);
            out.print("{\"message\":\"Student deleted successfully\"}");
        } else {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            out.print("{\"message\":\"Student not found\"}");
        }


        out.flush();
    }

}

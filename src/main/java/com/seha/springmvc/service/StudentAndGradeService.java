package com.seha.springmvc.service;


import com.seha.springmvc.models.*;
import com.seha.springmvc.repository.HistoryGradesDao;
import com.seha.springmvc.repository.MathGradesDao;
import com.seha.springmvc.repository.ScienceGradesDao;
import com.seha.springmvc.repository.StudentDao;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;
import org.springframework.ui.Model;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class StudentAndGradeService {

    @Autowired
    private StudentDao studentDao;


    @Autowired
    MathGradesDao mathGradesDao;

    @Autowired
    ScienceGradesDao scienceGradesDao;

    @Autowired
    HistoryGradesDao historyGradesDao;


    @Autowired
    @Qualifier("mathGrades")
    private MathGrade mathGrade;

    @Autowired
    @Qualifier("scienceGrades")
    private ScienceGrade scienceGrade;

    @Autowired
    @Qualifier("historyGrades")
    private HistoryGrade historyGrade;


    @Autowired
    private StudentGrades studentGrades;


    public void createStudent(String firstName, String lastName, String emailAddress){

        CollegeStudent student = new CollegeStudent(firstName,lastName,emailAddress);
        student.setId(0);

        studentDao.save(student);
    }

    public boolean checkIfStudentIsNull(int id) {

        Optional<CollegeStudent> student = studentDao.findById(id);

        if (student.isPresent())
        {
            return true;
        }

        return false;
    }

    public void deleteStudent(int id) {
        if (checkIfStudentIsNull(id))
        {
            studentDao.deleteById(id);

            mathGradesDao.deleteByStudentId(id);
            scienceGradesDao.deleteByStudentId(id);
            historyGradesDao.deleteByStudentId(id);
        }



    }


    public Iterable<CollegeStudent> getGradeBook() {
        return studentDao.findAll();
    }


    public boolean createGrade(double grade, int studentId, String gradeType) {

        if (!checkIfStudentIsNull(studentId)) {
            return false;
        }

        if ((grade >= 0) && (grade <= 20)){
            if (gradeType.equals("math")){

                mathGrade.setId(0);
                mathGrade.setGrade(grade);
                mathGrade.setStudentId(studentId);

                mathGradesDao.save(mathGrade);

                return true;
            }

            if (gradeType.equals("science")){

                scienceGrade.setId(0);
                scienceGrade.setGrade(grade);
                scienceGrade.setStudentId(studentId);

                scienceGradesDao.save(scienceGrade);

                return true;
            }

            if (gradeType.equals("history")){

                historyGrade.setId(0);
                historyGrade.setGrade(grade);
                historyGrade.setStudentId(studentId);

                historyGradesDao.save(historyGrade);

                return true;
            }

        }

        return false;
    }

    public int deleteGrade(int gradeId, String gradeType) {

        int studentId = 0;

        if (gradeType.equals("math")){
            Optional<MathGrade> mathGrade = mathGradesDao.findById(gradeId);

            if (mathGrade.isEmpty()){
                return studentId;   //0
            }

            studentId = mathGrade.get().getId();
            mathGradesDao.deleteById(gradeId);
        }

        if (gradeType.equals("science")){
            Optional<ScienceGrade> scienceGrade = scienceGradesDao.findById(gradeId);

            if (scienceGrade.isEmpty()){
                return studentId;   //0
            }

            studentId = scienceGrade.get().getId();
            scienceGradesDao.deleteById(gradeId);
        }

        if (gradeType.equals("history")){
            Optional<HistoryGrade> historyGrade = historyGradesDao.findById(gradeId);

            if (historyGrade.isEmpty()){
                return studentId;   //0
            }

            studentId = historyGrade.get().getId();
            historyGradesDao.deleteById(gradeId);
        }


        return studentId;
    }

    public GradebookCollegeStudent studentInformation(int id) {

        Optional<CollegeStudent> student = studentDao.findById(id);

        if (student.isEmpty()){
            return null;
        }

        Iterable<MathGrade> mathGrades = mathGradesDao.findGradeByStudentId(id);
        Iterable<ScienceGrade> scienceGrades = scienceGradesDao.findGradeByStudentId(id);
        Iterable<HistoryGrade> historyGrades = historyGradesDao.findGradeByStudentId(id);

        List<Grade> mathGradeList = new ArrayList<>();
        mathGrades.forEach(mathGradeList::add);

        List<Grade> scienceGradeList = new ArrayList<>();
        scienceGrades.forEach(scienceGradeList::add);

        List<Grade> historyGradeList = new ArrayList<>();
        historyGrades.forEach(historyGradeList::add);

        studentGrades.setMathGradeResults(mathGradeList);
        studentGrades.setScienceGradeResults(scienceGradeList);
        studentGrades.setHistoryGradeResults(historyGradeList);

        return new GradebookCollegeStudent(
                student.get().getId(),
                student.get().getFirstname(),
                student.get().getLastname(),
                student.get().getEmailAddress(),
                studentGrades
        );
    }

    public void configureStudentInformationModel(int id, Model model){

        double mathAverage = 0.0;
        double scienceAverage = 0.0;
        double historyAverage = 0.0;

        GradebookCollegeStudent studentEntity = studentInformation(id);

        model.addAttribute("student", studentEntity);

        if (!studentEntity.getStudentGrades().getMathGradeResults().isEmpty()) {
            mathAverage = studentEntity.getStudentGrades()
                    .findGradePointAverage(studentEntity.getStudentGrades().getMathGradeResults());
            model.addAttribute("mathAverage", mathAverage);
        } else {
            model.addAttribute("mathAverage", "N/A");
        }

        if (!studentEntity.getStudentGrades().getScienceGradeResults().isEmpty()) {
            scienceAverage = studentEntity.getStudentGrades()
                    .findGradePointAverage(studentEntity.getStudentGrades().getScienceGradeResults());
            model.addAttribute("scienceAverage", scienceAverage);
        } else {
            model.addAttribute("scienceAverage", "N/A");
        }

        if (!studentEntity.getStudentGrades().getHistoryGradeResults().isEmpty()) {
            historyAverage = studentEntity.getStudentGrades()
                    .findGradePointAverage(studentEntity.getStudentGrades().getHistoryGradeResults());
            model.addAttribute("historyAverage", historyAverage);
        } else {
            model.addAttribute("historyAverage", "N/A");
        }
    }


}

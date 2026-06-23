package com.seha.springmvc;

import com.seha.springmvc.models.*;
import com.seha.springmvc.repository.HistoryGradesDao;
import com.seha.springmvc.repository.MathGradesDao;
import com.seha.springmvc.repository.ScienceGradesDao;
import com.seha.springmvc.repository.StudentDao;
import com.seha.springmvc.service.StudentAndGradeService;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.context.jdbc.Sql;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@TestPropertySource("/application.properties")
public class StudentAndGradeServiceTest {

    @Autowired
    private StudentAndGradeService studentService;


    @Autowired
    private StudentDao studentDao;


    @Autowired
    private MathGradesDao mathGradesDao;

    @Autowired
    private ScienceGradesDao scienceGradesDao;


    @Autowired
    private HistoryGradesDao historyGradesDao;

    @Autowired
    private JdbcTemplate jdbc;


    @Value("${sql.script.create.student}")
    private String sqlAddStudent;

    @Value("${sql.script.create.math.grade}")
    private String sqlAddMathGrade;

    @Value("${sql.script.create.science.grade}")
    private String sqlAddScienceGrade;

    @Value("${sql.script.create.history.grade}")
    private String sqlAddHistoryGrade;


    @Value("${sql.script.delete.student}")
    private String sqlDeleteStudent;

    @Value("${sql.script.delete.math.grade}")
    private String sqlDeleteMathGrade;

    @Value("${sql.script.delete.science.grade}")
    private String sqlDeleteScienceGrade;

    @Value("${sql.script.delete.history.grade}")
    private String sqlDeleteHistoryGrade;


    @DisplayName("Setup Database")
    @BeforeEach
    public void beforeEach(){

        jdbc.execute(sqlAddStudent);
        jdbc.execute(sqlAddMathGrade);
        jdbc.execute(sqlAddScienceGrade);
        jdbc.execute(sqlAddHistoryGrade);

        //System.out.println("Setup Database done");
    }

    @DisplayName("Cleanup after Transaction")
    @AfterEach
    public void afterEach(){

        jdbc.execute(sqlDeleteStudent);
        jdbc.execute(sqlDeleteMathGrade);
        jdbc.execute(sqlDeleteScienceGrade);
        jdbc.execute(sqlDeleteHistoryGrade);

        //System.out.println("Cleanup after Transaction is done");
    }

    @Test
    public void createStudentService(){

        //studentService.createStudent("Edward","Teach", "teach@seha.com");

        CollegeStudent student = studentDao.findByEmailAddress("teach@seha.com");

        assertEquals("teach@seha.com", student.getEmailAddress(), "find by email");
    }

    @Test
    public void isStudentNullCheck(){
        assertTrue(studentService.checkIfStudentIsNull(1));
        assertFalse(studentService.checkIfStudentIsNull(20));
    }

    @Test
    public void deleteStudentService(){
        Optional<CollegeStudent> collegeStudent = studentDao.findById(1);
        //System.out.println(collegeStudent);

        Optional<MathGrade> deletedMathGrade = mathGradesDao.findById(1);
        Optional<ScienceGrade> deletedScienceGrade = scienceGradesDao.findById(1);
        Optional<HistoryGrade> deletedHistoryGrade = historyGradesDao.findById(1);

        assertTrue(collegeStudent.isPresent(), "Return true");
        assertTrue(deletedMathGrade.isPresent(), "Return true");
        assertTrue(deletedScienceGrade.isPresent(), "Return true");
        assertTrue(deletedHistoryGrade.isPresent(), "Return true");

        studentService.deleteStudent(1);

        collegeStudent = studentDao.findById(1);
        deletedMathGrade = mathGradesDao.findById(1);
        deletedScienceGrade = scienceGradesDao.findById(1);
        deletedHistoryGrade = historyGradesDao.findById(1);

        assertFalse(collegeStudent.isPresent(), "Return false");
        assertFalse(deletedMathGrade.isPresent(), "Return false");
        assertFalse(deletedScienceGrade.isPresent(), "Return false");
        assertFalse(deletedHistoryGrade.isPresent(), "Return false");
    }

    @Sql("/insertData.sql")
    @Test
    public void getGradeBookService(){

        //get all students from db
        Iterable<CollegeStudent> collegeStudentIterable = studentService.getGradeBook();

        List<CollegeStudent> collegeStudents = new ArrayList<>();

        for (CollegeStudent collegeStudent : collegeStudentIterable){
            collegeStudents.add(collegeStudent);
        }

        assertEquals(5, collegeStudents.size());
    }


    @Test
    public void createGradeService(){

        //Create the grades
        assertTrue(studentService.createGrade(16.50,1,"math"));
        assertTrue(studentService.createGrade(17.50,1,"science"));
        assertTrue(studentService.createGrade(18.50,1,"history"));

        //Get all grades with studentId
        Iterable<MathGrade> mathGrades = mathGradesDao.findGradeByStudentId(1);
        Iterable<ScienceGrade> scienceGrades = scienceGradesDao.findGradeByStudentId(1);
        Iterable<HistoryGrade> historyGrades = historyGradesDao.findGradeByStudentId(1);

        //Verify there is grades
        //assertTrue(mathGrades.iterator().hasNext(), "student has math grades");
        //assertTrue(((Collection<MathGrade>) mathGrades).size() == 2, "student has math grades");
        assertEquals(2, ((Collection<MathGrade>) mathGrades).size(), "student has math grades");

        //assertTrue(((Collection<ScienceGrade>) scienceGrades).size() == 2, "student has science grades");
        assertEquals(2, ((Collection<ScienceGrade>) scienceGrades).size(), "student has science grades");

        //assertTrue(((Collection<HistoryGrade>) historyGrades).size() == 2, "student has history grades");
        assertEquals(2, ((Collection<HistoryGrade>) historyGrades).size(), "student has history grades");

    }


    @Test
    public void createGradeServiceReturnFalse() {
        assertFalse(studentService.createGrade(40,1,"math"));
        assertFalse(studentService.createGrade(-5,1,"math"));
        assertFalse(studentService.createGrade(15,2,"math"));
        assertFalse(studentService.createGrade(15,1,"Music"));

    }

    @Test
    public void deleteGradeService(){

        assertEquals(1, studentService.deleteGrade(1,"math"),
                "return studentId \"1\" after deletion");

        assertEquals(1, studentService.deleteGrade(1,"science"),
                "return studentId \"1\" after deletion");

        assertEquals(1, studentService.deleteGrade(1,"history"),
                "return studentId \"1\" after deletion");

    }

    @Test
    public void deleteGradeServiceReturnStudentIdOfZero(){

        assertEquals(0, studentService.deleteGrade(0,"math"),
                "return studentId \"0\", gradeId should be different than 0");

        assertEquals(0, studentService.deleteGrade(1,"Music"),
                "return studentId \"0\", gradeType should be one these three: " +
                        "math,science,history");

    }

    @Test
    public void studentInformation(){

        GradebookCollegeStudent gradebookCollegeStudent = studentService.studentInformation(1);

        assertNotNull(gradebookCollegeStudent, "should not be null");
        assertEquals(1, gradebookCollegeStudent.getId());
        assertEquals("Edward", gradebookCollegeStudent.getFirstname());
        assertEquals("Teach", gradebookCollegeStudent.getLastname());
        assertEquals("teach@seha.com", gradebookCollegeStudent.getEmailAddress());

        //assertTrue(gradebookCollegeStudent.getStudentGrades().getMathGradeResults().size() == 1);
        assertEquals(1, gradebookCollegeStudent.getStudentGrades().getMathGradeResults().size());
        assertEquals(1, gradebookCollegeStudent.getStudentGrades().getScienceGradeResults().size());
        assertEquals(1, gradebookCollegeStudent.getStudentGrades().getHistoryGradeResults().size());

    }

    @Test
    public void studentInformationServiceReturnNull(){

        GradebookCollegeStudent gradebookCollegeStudent = studentService.studentInformation(0);

        assertNull(gradebookCollegeStudent);

    }


}

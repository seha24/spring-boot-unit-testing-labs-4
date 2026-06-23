package com.seha.springmvc;

import com.seha.springmvc.models.CollegeStudent;
import com.seha.springmvc.models.GradebookCollegeStudent;
import com.seha.springmvc.repository.StudentDao;
import com.seha.springmvc.service.StudentAndGradeService;
import org.junit.jupiter.api.*;
import org.mockito.Mock;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.ModelAndViewAssert;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;
import org.springframework.web.servlet.ModelAndView;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.Arrays;
import java.util.List;


@TestPropertySource("/application.properties")
@AutoConfigureMockMvc
@SpringBootTest
public class GradeBookControllerTest {

    private static MockHttpServletRequest request;


    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private MockMvc mockMvc;

    @Mock
    private StudentAndGradeService studentAndGradeServiceMock;

    @Autowired
    StudentDao studentDao;


    @BeforeAll
    public static void setup(){
        request = new MockHttpServletRequest();
        request.setParameter("firstname","Davy");
        request.setParameter("lastname","Jones");
        request.setParameter("emailAddress","jones@seha.com");
    }


    @BeforeEach
    public void beforeEach(){
        jdbc.execute(
                "insert into student(firstname,lastname,email_address) " +
                        "values ('Edward','Teach','teach@seha.com')"
        );
    }

    @DisplayName("Cleanup after Transaction")
    @AfterEach
    public void afterEach(){
        jdbc.execute("DELETE FROM student");
        jdbc.execute("ALTER TABLE student ALTER COLUMN ID RESTART WITH 1");
    }

    @Test
    public void getStudentsHttpRequest() throws Exception{
        CollegeStudent student1 = new GradebookCollegeStudent("Walter",
                "White",
                "white@seha.com");

        CollegeStudent student2 = new GradebookCollegeStudent("Hank",
                "Schrader",
                "schrader@seha.com");

        List<CollegeStudent> collegeStudents = Arrays.asList(student1,student2);

        when(studentAndGradeServiceMock.getGradeBook()).thenReturn(collegeStudents);

        assertIterableEquals(collegeStudents, studentAndGradeServiceMock.getGradeBook());

        MvcResult mvcResult = mockMvc.perform(
                MockMvcRequestBuilders.get("/"))
                .andExpect(status().isOk())
                .andReturn();

        ModelAndView mav = mvcResult.getModelAndView();

        Assertions.assertNotNull(mav);
        ModelAndViewAssert.assertViewName(mav, "index");
    }

    @Test
    public void createStudentHttpRequest() throws Exception{

        CollegeStudent student1 = new CollegeStudent("Thomas",
                "Tew","tew@seha.com");

        List<CollegeStudent> collegeStudents = List.of(student1);

        when(studentAndGradeServiceMock.getGradeBook()).thenReturn(collegeStudents);

        assertIterableEquals(collegeStudents, studentAndGradeServiceMock.getGradeBook());


        MvcResult mvcResult = mockMvc.perform(post("/")
                .contentType(MediaType.APPLICATION_JSON)
                .param("firstname", request.getParameter("firstname"))
                .param("lastname", request.getParameter("lastname"))
                .param("emailAddress", request.getParameter("emailAddress"))

        )
                .andExpect(status().isOk())
                .andReturn();

        ModelAndView mav = mvcResult.getModelAndView();

        Assertions.assertNotNull(mav);
        ModelAndViewAssert.assertViewName(mav, "index");


        CollegeStudent studentToVerify = studentDao.findByEmailAddress("jones@seha.com");

        assertNotNull(studentToVerify , "student is not in db");
    }


    @Test
    public void deleteStudentHttpRequest() throws Exception{

        assertTrue(studentDao.findById(1).isPresent());

        MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders
                        .get("/delete/student/{id}", 1))
                        .andExpect(status().isOk())
                        .andReturn();

        ModelAndView mav = mvcResult.getModelAndView();

        assertNotNull(mav);
        ModelAndViewAssert.assertViewName(mav, "index");

        assertFalse(studentDao.findById(1).isPresent());

    }

    @Test
    public void deleteStudentHttpRequestForErrorPage() throws Exception{

        MvcResult mvcResult = mockMvc.perform(MockMvcRequestBuilders
                .get("/delete/student/{id}", 10))
                .andExpect(status().isOk())
                .andReturn();

        ModelAndView mav = mvcResult.getModelAndView();

        assertNotNull(mav);
        ModelAndViewAssert.assertViewName(mav, "error");

    }


}

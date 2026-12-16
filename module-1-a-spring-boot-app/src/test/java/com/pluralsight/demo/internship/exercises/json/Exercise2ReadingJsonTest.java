package com.pluralsight.demo.internship.exercises.json;

import com.jayway.jsonpath.DocumentContext;
import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.IOException;
import java.io.InputStream;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Module 1 - Exercise 2: Reading JSON.
 * <p>
 * Every test answers one question from the workbook. The JsonPath expression in each test is
 * "the path you followed to find it". These are the same kind of paths that jsonPath(...) uses
 * in the controller tests of Module 4 ($ = the root, [0] = first item of a list).
 */
class Exercise2ReadingJsonTest {

    private static DocumentContext json;

    @BeforeAll
    static void loadJson() throws IOException {
        try (InputStream in = Exercise2ReadingJsonTest.class
                .getResourceAsStream("/exercises/json/exercise-2-company.json")) {
            json = JsonPath.parse(in);
        }
    }

    @Test
    void q01_whatYearWasTheCompanyFounded() {
        assertEquals(2019, (int) json.read("$.founded"));
    }

    @Test
    void q02_howManyDepartmentsDoesTheCompanyHave() {
        assertEquals(3, (int) json.read("$.departments.length()"));
    }

    @Test
    void q03_onWhichFloorDoesTheItDepartmentSit() {
        // departments -> second department (index 1) -> floor
        assertEquals("IT", json.read("$.departments[1].name"));
        assertEquals(3, (int) json.read("$.departments[1].floor"));
    }

    @Test
    void q04_howManyEmployeesWorkInSales() {
        assertEquals(3, (int) json.read("$.departments[2].employees.length()"));
    }

    @Test
    void q05_whatIsSpongeBobsThirdHobby() {
        // Lists start counting at 0, so the third hobby is index 2
        assertEquals("bubble blowing", json.read("$.departments[0].employees[0].hobbies[2]"));
    }

    @Test
    void q06_whoLivesAt122ConchStreet() {
        List<String> names = json.read("$.departments[*].employees[?(@.address.street == '122 Conch Street')].name");
        assertEquals(List.of("Squidward Tentacles"), names);
    }

    @Test
    void q07_whatIsKarenPlanktonsJobTitle() {
        assertEquals("Database Administrator", json.read("$.departments[1].employees[2].jobTitle"));
    }

    @Test
    void q08_whichEmployeesAreNotFullTime() {
        List<String> names = json.read("$.departments[*].employees[?(@.fullTime == false)].name");
        assertEquals(List.of("Gary the Snail", "Pearl Krabs"), names);
    }

    @Test
    void q09_whoSharesTheSameAddress() {
        // SpongeBob and his pet snail Gary live together; Pearl is Mr. Krabs' daughter.
        List<String> conchStreet = json.read("$..employees[?(@.address.street == '124 Conch Street')].name");
        List<String> anchorWay = json.read("$..employees[?(@.address.street == '3541 Anchor Way')].name");
        assertEquals(List.of("SpongeBob SquarePants", "Gary the Snail"), conchStreet);
        assertEquals(List.of("Mr. Krabs", "Pearl Krabs"), anchorWay);
    }

    @Test
    void q10_whatIsPatrickStarsSecondInterest() {
        assertEquals("doing nothing professionally", json.read("$.departments[2].employees[0].interests[1]"));
    }

    @Test
    void q11_howManyHobbiesDoesSandyCheeksHave() {
        assertEquals(4, (int) json.read("$.departments[1].employees[0].hobbies.length()"));
    }

    @Test
    void q12_whatIsTheZipCodeOfTheEmployeeWhoPlaysClarinet() {
        List<String> zipCodes = json.read("$..employees[?('clarinet' in @.hobbies)].address.zipCode");
        assertEquals(List.of("BB-1003"), zipCodes);
    }

    @Test
    void q13_whoIsTheYoungestEmployee() {
        List<Map<String, Object>> employees = json.read("$..employees[*]");
        Map<String, Object> youngest = employees.stream()
                .min(Comparator.comparingInt(e -> (Integer) e.get("age")))
                .orElseThrow();
        assertEquals("Pearl Krabs", youngest.get("name"));
        assertEquals(23, youngest.get("age"));
    }

    @Test
    void q14_whichDepartmentHasTheMostEmployees() {
        // HR = 2, IT = 4, Sales = 3
        List<Map<String, Object>> departments = json.read("$.departments[*]");
        Map<String, Object> biggest = departments.stream()
                .max(Comparator.comparingInt(d -> ((List<?>) d.get("employees")).size()))
                .orElseThrow();
        assertEquals("IT", biggest.get("name"));
    }

    @Test
    void q15_whatTypeIsTheValueOfActive() {
        // true without quotes -> a boolean, not the string "true"
        Object active = json.read("$.active");
        assertInstanceOf(Boolean.class, active);
        assertTrue((Boolean) active);
    }
}

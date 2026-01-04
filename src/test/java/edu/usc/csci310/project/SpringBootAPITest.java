//package edu.usc.csci310.project;
//
//import org.junit.jupiter.api.Test;
//import org.mockito.MockedStatic;
//import org.springframework.boot.SpringApplication;
//import org.springframework.boot.autoconfigure.SpringBootApplication;
//import org.springframework.stereotype.Controller;
//
//import javax.swing.*;
//import static org.junit.jupiter.api.Assertions.*;
//import static org.mockito.Mockito.mockStatic;
//
//class SpringBootAPITest {
//
//    @Test
//    void main() {
//        MockedStatic<SpringApplication> springApp = mockStatic(SpringApplication.class);
//        SpringBootAPI.main(new String[0]);
//    }
//
//    @Test
//    void redirect() {
//        SpringBootAPI api = new SpringBootAPI();
//        assertEquals("forward:/", api.redirect());
//    }
//}

package edu.usc.csci310.project;

import edu.usc.csci310.project.SpringBootAPI;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;
import org.springframework.boot.SpringApplication;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SpringBootAPITest {

    @Test
    void main() {

        try (MockedStatic<SpringApplication> mockSpring = mockStatic(SpringApplication.class)) {

            mockSpring.when(() -> SpringApplication.run(SpringBootAPI.class, new String[]{}))
                    .thenReturn(null);


            assertDoesNotThrow(() -> SpringBootAPI.main(new String[]{}));


            mockSpring.verify(() -> SpringApplication.run(SpringBootAPI.class, new String[]{}),
                    times(1));
        }
    }

    @Test
    void redirect() {

        SpringBootAPI sp = new SpringBootAPI();

        assertEquals("forward:/", sp.redirect());
    }
}

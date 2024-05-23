package dev.pp.historyweb.api.test;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api")
public class TestController {

    @Autowired
    private TestService testService;

    @PostMapping("/testSave")
    public Test testSave(@RequestBody Test test) {
        String title = test.getTitle();
        double param = test.getParamTest();
        return testService.saveTest(test);
    }
}

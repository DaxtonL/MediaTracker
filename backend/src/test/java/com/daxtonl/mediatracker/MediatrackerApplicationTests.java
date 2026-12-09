package com.daxtonl.mediatracker;

import com.daxtonl.mediatracker.demo.DemoResetRunner;
import com.daxtonl.mediatracker.demo.DemoResetService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.context.ApplicationContext;

import static org.junit.jupiter.api.Assertions.assertEquals;

@SpringBootTest
class MediatrackerApplicationTests {

	@Test
	void contextLoads() {
	}

	// The demo reset deletes all data, so it must never exist in a normal run.
	@Test
	void demoResetIsOffByDefault(@Autowired ApplicationContext context) {
		assertEquals(0, context.getBeanNamesForType(DemoResetService.class).length);
		assertEquals(0, context.getBeanNamesForType(DemoResetRunner.class).length);
	}

}

package com.hp.embabel.agent.first_agent;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest(
		classes = BookAgentApplication.class,
		properties = "embabel.agent.shell.interactive.enabled=false")
class FirstAgentApplicationTests {

	@Test
	void contextLoads() {
	}

}

package viewton.materialized_viewton.core;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.jooq.DSLContext;
import org.jooq.SQLDialect;
import org.jooq.impl.DSL;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import javax.sql.DataSource;

@Configuration
public class JooqConfig {

	@Bean
	DSLContext dslContext(DataSource ds) { return DSL.using(ds, SQLDialect.POSTGRES); }

	@Bean
	ObjectMapper objectMapper() { return new ObjectMapper(); }
}
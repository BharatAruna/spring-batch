package com.example.config;

import com.example.model.User;
import jakarta.transaction.Transactional;
import org.junit.jupiter.api.Test;
import org.springframework.batch.item.database.JdbcCursorItemReader;
import org.springframework.batch.test.context.SpringBatchTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.test.context.SpringBootTest;
import static org.assertj.core.api.AssertionsForClassTypes.assertThat;

@SpringBootTest
@Transactional
@SpringBatchTest
public class SpringBatchH2DBConfigTest {

    @Autowired
    @Qualifier("h2Reader")
    private JdbcCursorItemReader<User> reader;


    @Test
    public void testJdbcReader() throws Exception {
        reader.open(new org.springframework.batch.item.ExecutionContext());

        User user;
        int count = 0;

        while ((user = reader.read()) != null) {
            System.out.println("Read: " + user.getFirstName() + " - " + user.getEmail());
            assertThat(user.getEmail()).contains("@");
            count++;
        }

        reader.close();

        assertThat(count).isEqualTo(2);
    }
}

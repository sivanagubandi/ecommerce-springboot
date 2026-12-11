package com.jtspringproject.JtSpringProject;
import com.jtspringproject.JtSpringProject.dao.userDao;
import com.jtspringproject.JtSpringProject.models.User;
import com.jtspringproject.JtSpringProject.services.userService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
@SpringBootTest
@Transactional
class DatabasePersistenceTest {
 @Autowired userService users;
 @Autowired userDao dao;
 @Test void persistAndRetrieveAccount() {
  String name="ci-"+UUID.randomUUID();
  User user=new User();
  user.setUsername(name); user.setEmail("ci@example.com");
  user.setPassword("ci-test-password"); user.setRole("ROLE_NORMAL"); user.setAddress("test");
  users.addUser(user);
  User stored=dao.getUserByUsername(name);
  assertNotNull(stored); assertTrue(stored.getId()>0);
  assertNotEquals("ci-test-password",stored.getPassword());
 }
}

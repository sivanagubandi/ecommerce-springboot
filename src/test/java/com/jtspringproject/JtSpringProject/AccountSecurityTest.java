package com.jtspringproject.JtSpringProject;
import com.jtspringproject.JtSpringProject.dao.userDao;
import com.jtspringproject.JtSpringProject.models.User;
import com.jtspringproject.JtSpringProject.services.userService;
import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class AccountSecurityTest {
 @Test void newPasswordIsHashed() {
  userDao dao=mock(userDao.class);
  BCryptPasswordEncoder encoder=new BCryptPasswordEncoder();
  userService service=new userService(dao,encoder);
  User user=new User(); user.setPassword("test-password-123");
  service.addUser(user);
  assertTrue(encoder.matches("test-password-123",user.getPassword()));
  assertNotEquals("test-password-123",user.getPassword());
  verify(dao).saveUser(user);
 }
 @Test void cannotChangeAnotherAccount() {
  userDao dao=mock(userDao.class);
  User user=new User(); user.setUsername("alice");
  when(dao.getUserByUsername("alice")).thenReturn(user);
  userService service=new userService(dao,new BCryptPasswordEncoder());
  assertThrows(ResponseStatusException.class,()->service.updateUserProfile("alice","bob","a@example.com","","address"));
  verify(dao,never()).saveUser(any());
 }
}

package com.jtspringproject.JtSpringProject;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;
import com.jtspringproject.JtSpringProject.dao.userDao;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class WebSecurityIntegrationTest {
 @Autowired MockMvc mvc;
 @Autowired userDao dao;
 @Test void anonymousAndRoleRestrictions() throws Exception {
  mvc.perform(get("/cart")).andExpect(status().is3xxRedirection());
  mvc.perform(get("/admin/products").with(user("customer").roles("USER"))).andExpect(status().isForbidden());
  mvc.perform(get("/admin/").with(user("admin").roles("ADMIN"))).andExpect(status().isOk());
  mvc.perform(post("/cart/add").with(user("customer").roles("USER")).param("id","1")).andExpect(status().isForbidden());
  mvc.perform(post("/admin/categories").with(user("customer").roles("USER")).with(csrf()).param("categoryname","blocked")).andExpect(status().isForbidden());
 }
 @Test void registrationLoginProfileAndLogout() throws Exception {
  String name="ci-"+UUID.randomUUID();
  mvc.perform(post("/newuserregister").with(csrf()).param("username",name).param("email","ci@example.com").param("password","ci-test-password").param("role","ROLE_ADMIN")).andExpect(redirectedUrl("/login"));
  assertEquals("ROLE_NORMAL",dao.getUserByUsername(name).getRole());
  MockHttpSession session=(MockHttpSession)mvc.perform(post("/userloginvalidate").with(csrf()).param("username",name).param("password","ci-test-password")).andExpect(redirectedUrl("/")).andReturn().getRequest().getSession(false);
  assertNotNull(session);
  mvc.perform(get("/cart").session(session)).andExpect(status().isOk()).andExpect(view().name("cartproduct"));
  mvc.perform(get("/buy").session(session)).andExpect(status().isOk()).andExpect(view().name("buy"));
  mvc.perform(post("/updateuser").session(session).with(csrf()).param("username","other-user").param("email","ci@example.com").param("password","").param("address","test")).andExpect(status().isBadRequest());
  mvc.perform(post("/logout").session(session).with(csrf())).andExpect(redirectedUrl("/login"));
 }
}

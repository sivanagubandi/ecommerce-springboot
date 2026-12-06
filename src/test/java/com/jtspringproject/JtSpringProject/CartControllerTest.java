package com.jtspringproject.JtSpringProject;
import com.jtspringproject.JtSpringProject.controller.CartController;
import com.jtspringproject.JtSpringProject.models.Product;
import com.jtspringproject.JtSpringProject.services.productService;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.ui.ExtendedModelMap;
import org.springframework.web.servlet.mvc.support.RedirectAttributesModelMap;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;
class CartControllerTest {
 @Test void stockLimitTotalsAndRemoval() {
  productService service=mock(productService.class);
  Product p=new Product(); p.setId(1); p.setPrice(100); p.setQuantity(2);
  when(service.getProduct(1)).thenReturn(p);
  CartController controller=new CartController(service);
  MockHttpSession session=new MockHttpSession();
  RedirectAttributesModelMap flash=new RedirectAttributesModelMap();
  controller.add(1,session,flash); controller.add(1,session,flash); controller.add(1,session,flash);
  ExtendedModelMap model=new ExtendedModelMap();
  controller.view(session,model);
  assertEquals(200L,model.get("total"));
  assertNotNull(flash.getFlashAttributes().get("msg"));
  controller.update(1,1,session,flash);
  controller.view(session,model); assertEquals(100L,model.get("total"));
  controller.remove(1,session); controller.view(session,model);
  assertEquals(0L,model.get("total"));
 }
 @Test void sessionsAreIsolated() {
  productService service=mock(productService.class);
  Product p=new Product(); p.setId(1); p.setPrice(100); p.setQuantity(2);
  when(service.getProduct(1)).thenReturn(p);
  CartController controller=new CartController(service);
  controller.add(1,new MockHttpSession(),new RedirectAttributesModelMap());
  ExtendedModelMap model=new ExtendedModelMap();
  controller.view(new MockHttpSession(),model); assertEquals(0L,model.get("total"));
 }
}

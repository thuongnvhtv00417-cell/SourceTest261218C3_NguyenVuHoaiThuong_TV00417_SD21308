package com.demo.testng.login;

import com.demo.model.User;
import com.demo.servlet.LoginServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.Test;

import static org.testng.Assert.assertEquals;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertNull;

/** TC_NG_01 - LoginServlet (BR-AUTH-04). */
public class TC_NG_01_LoginServletTestNG extends BaseServletTestNG {

    private final LoginServlet servlet = new LoginServlet();

    @Test(groups = {"regression"}, description = "TC_NG_01_01 GET /login chua dang nhap -> forward login.jsp")
    public void getLoginWithoutSessionForwardsToLoginPage() throws Exception {
        doGet(servlet);
        assertForward("/WEB-INF/views/login.jsp");
    }

    @Test(groups = {"regression"}, description = "TC_NG_01_02 GET /login da dang nhap -> redirect /bikes")
    public void getLoginWhenLoggedInRedirectsToBikes() throws Exception {
        loginSession("admin");
        doGet(servlet);
        assertRedirectEndsWith("/bikes");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_01_03 POST admin/Admin123 -> tao session, redirect /bikes")
    public void postValidCredentialsCreatesSessionAndRedirects() throws Exception {
        params.put("username", "admin");
        params.put("password", "Admin123");
        doPost(servlet);

        User user = (User) sessionAttrs.get("currentUser");
        assertNotNull(user, "Phai luu currentUser vao session");
        assertEquals(user.getUsername(), "admin");
        assertRedirectEndsWith("/bikes");
    }

    @Test(groups = {"regression"}, description = "TC_NG_01_04 POST sai mat khau -> error, forward login.jsp")
    public void postWrongPasswordShowsError() throws Exception {
        params.put("username", "admin");
        params.put("password", "Wrong123");
        doPost(servlet);

        assertNull(sessionAttrs.get("currentUser"));
        assertErrorAttributeSet();
        assertForward("/WEB-INF/views/login.jsp");
    }

    @Test(groups = {"regression"}, description = "TC_NG_01_05 POST tai khoan bi khoa -> error khoa, forward login.jsp")
    public void postLockedAccountShowsLockedError() throws Exception {
        params.put("username", "locked");
        params.put("password", "Locked123");
        doPost(servlet);

        assertNull(sessionAttrs.get("currentUser"));
        assertErrorAttributeSet();
        assertForward("/WEB-INF/views/login.jsp");
    }
}
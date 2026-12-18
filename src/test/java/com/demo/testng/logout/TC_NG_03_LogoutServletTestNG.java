package com.demo.testng.logout;

import com.demo.servlet.LogoutServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.Test;

import static org.mockito.Mockito.verify;

/** TC_NG_03 - LogoutServlet (BR-AUTH-04 muc 5). */
public class TC_NG_03_LogoutServletTestNG extends BaseServletTestNG {

    private final LogoutServlet servlet = new LogoutServlet();

    @Test(groups = {"regression"}, description = "TC_NG_03_01 GET /logout co session -> invalidate, redirect /login")
    public void logoutInvalidatesSessionAndRedirectsToLogin() throws Exception {
        loginSession("staff");
        doGet(servlet);

        verify(session).invalidate();
        assertRedirectEndsWith("/login");
    }
}
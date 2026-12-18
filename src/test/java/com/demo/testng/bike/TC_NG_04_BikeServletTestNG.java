package com.demo.testng.bike;

import com.demo.servlet.BikeServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.Test;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/** TC_NG_04 - BikeServlet: phan quyen truy cap /bikes (BR-BIKE-01). */
public class TC_NG_04_BikeServletTestNG extends BaseServletTestNG {

    private final BikeServlet servlet = new BikeServlet();

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_04_01 GET /bikes chua dang nhap -> redirect /login")
    public void unauthenticatedGetRedirectsToLogin() throws Exception {
        doGet(servlet);
        assertRedirectEndsWith("/login");
        assertNoForwardTo("/WEB-INF/views/bikes.jsp");
    }

    @Test(groups = {"regression"}, description = "TC_NG_04_02 POST /bikes chua dang nhap -> redirect /login, khong xu ly them")
    public void unauthenticatedPostRedirectsAndDoesNotProcess() throws Exception {
        params.put("action", "create");
        params.put("code", "BK-NEW1");
        params.put("name", "Xe test");
        params.put("hourlyRate", "10000");
        params.put("batteryLevel", "80");
        params.put("station", "Tram A");
        doPost(servlet);

        assertRedirectEndsWith("/login");
        verify(request, never()).getRequestDispatcher(anyString());
    }

    @Test(groups = {"regression"}, description = "TC_NG_04_03 GET /bikes da dang nhap -> forward bikes.jsp")
    public void authenticatedGetForwardsToBikesPage() throws Exception {
        loginSession("staff");
        doGet(servlet);
        assertForward("/WEB-INF/views/bikes.jsp");
    }
}
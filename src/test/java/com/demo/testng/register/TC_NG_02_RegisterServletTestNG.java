package com.demo.testng.register;

import com.demo.repository.DataStore;
import com.demo.servlet.RegisterServlet;
import com.demo.testng.BaseServletTestNG;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;

import static org.testng.Assert.assertNotNull;

/** TC_NG_02 - RegisterServlet (BR-AUTH-03, BR-AUTH-04). */
public class TC_NG_02_RegisterServletTestNG extends BaseServletTestNG {

    private final RegisterServlet servlet = new RegisterServlet();

    private void fillForm(String username, String email, String password, String confirm) {
        params.put("username", username);
        params.put("email", email);
        params.put("password", password);
        params.put("confirmPassword", confirm);
    }

    @Test(groups = {"regression"}, description = "TC_NG_02_01 GET /register -> forward register.jsp")
    public void getRegisterForwardsToRegisterPage() throws Exception {
        doGet(servlet);
        assertForward("/WEB-INF/views/register.jsp");
    }

    @Test(groups = {"smoke", "regression"}, description = "TC_NG_02_02 POST du lieu hop le -> redirect /login?registered=true")
    public void postValidRegistrationRedirectsToLogin() throws Exception {
        fillForm("rider_ng", "rider_ng@evbike.vn", "Pass123", "Pass123");
        doPost(servlet);

        assertRedirectEndsWith("/login?registered=true");
        assertNotNull(DataStore.getInstance().findUserByUsername("rider_ng"));
    }

    @DataProvider(name = "invalidRegister")
    public Object[][] invalidRegister() {
        return new Object[][]{
                {"TC_NG_02_03 username trung 'admin'", "admin", "new3@evbike.vn", "Pass123", "Pass123"},
                {"TC_NG_02_04 email sai dinh dang", "new_ng4", "userevbike.vn", "Pass123", "Pass123"},
                {"TC_NG_02_05 xac nhan mat khau khong khop", "new_ng5", "new5@evbike.vn", "Pass123", "Pass999"}
        };
    }

    @Test(dataProvider = "invalidRegister", groups = {"regression"})
    public void invalidRegistrationShowsErrorAndForwardsBack(String desc, String username,
                                                             String email, String password, String confirm)
            throws Exception {
        fillForm(username, email, password, confirm);
        doPost(servlet);

        assertErrorAttributeSet();
        assertForward("/WEB-INF/views/register.jsp");
    }
}
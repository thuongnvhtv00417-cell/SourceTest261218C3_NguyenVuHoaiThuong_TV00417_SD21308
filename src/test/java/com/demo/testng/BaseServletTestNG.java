package com.demo.testng;

import com.demo.repository.DataStore;
import jakarta.servlet.RequestDispatcher;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import org.mockito.ArgumentCaptor;
import org.mockito.ArgumentMatchers;
import org.testng.annotations.BeforeMethod;

import java.io.IOException;
import java.lang.reflect.Method;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.testng.Assert.assertNotNull;
import static org.testng.Assert.assertTrue;

/**
 * Lop nen cho cac test Servlet: mock request/response/session/dispatcher va
 * reset DataStore truoc moi test (BR-AUTH, BR-BIKE).
 */
public abstract class BaseServletTestNG {

    protected HttpServletRequest request;
    protected HttpServletResponse response;
    protected HttpSession session;
    protected RequestDispatcher dispatcher;

    protected final Map<String, String> params = new HashMap<>();
    protected final Map<String, Object> requestAttrs = new HashMap<>();
    protected final Map<String, Object> sessionAttrs = new HashMap<>();
    private boolean hasSession;

    @BeforeMethod(alwaysRun = true)
    public void baseSetUp() {
        DataStore.getInstance().reset();
        params.clear();
        requestAttrs.clear();
        sessionAttrs.clear();
        hasSession = false;

        request = mock(HttpServletRequest.class);
        response = mock(HttpServletResponse.class);
        session = mock(HttpSession.class);
        dispatcher = mock(RequestDispatcher.class);

        when(request.getParameter(anyString())).thenAnswer(inv -> params.get(inv.<String>getArgument(0)));
        when(request.getSession(false)).thenAnswer(inv -> hasSession ? session : null);
        when(request.getSession(true)).thenReturn(session);
        when(request.getSession()).thenReturn(session);
        when(request.getContextPath()).thenReturn("");
        when(request.getRequestDispatcher(anyString())).thenReturn(dispatcher);
        when(request.getAttribute(anyString())).thenAnswer(inv -> requestAttrs.get(inv.<String>getArgument(0)));
        doAnswer(inv -> {
            requestAttrs.put(inv.<String>getArgument(0), inv.getArgument(1));
            return null;
        }).when(request).setAttribute(anyString(), any());

        when(session.getAttribute(anyString())).thenAnswer(inv -> sessionAttrs.get(inv.<String>getArgument(0)));
        doAnswer(inv -> {
            sessionAttrs.put(inv.<String>getArgument(0), inv.getArgument(1));
            return null;
        }).when(session).setAttribute(anyString(), any());
    }

    /** Gia lap nguoi dung da dang nhap: co session va currentUser. */
    protected void loginSession(String username) {
        hasSession = true;
        sessionAttrs.put("currentUser", DataStore.getInstance().findUserByUsername(username));
    }

    protected void doGet(HttpServlet servlet) throws Exception {
        invoke(servlet, "doGet");
    }

    protected void doPost(HttpServlet servlet) throws Exception {
        invoke(servlet, "doPost");
    }

    /** doGet/doPost la protected nen goi qua reflection. */
    private void invoke(HttpServlet servlet, String name) throws Exception {
        Method method = null;
        for (Class<?> c = servlet.getClass(); c != null && method == null; c = c.getSuperclass()) {
            try {
                method = c.getDeclaredMethod(name, HttpServletRequest.class, HttpServletResponse.class);
            } catch (NoSuchMethodException ignored) {
                // thu lop cha
            }
        }
        if (method == null) {
            throw new NoSuchMethodException(name);
        }
        method.setAccessible(true);
        method.invoke(servlet, request, response);
    }

    protected void assertRedirectEndsWith(String suffix) throws IOException {
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(response).sendRedirect(captor.capture());
        assertTrue(captor.getValue().endsWith(suffix), "Redirect thuc te: " + captor.getValue());
    }

    protected void assertNoRedirect() throws IOException {
        verify(response, never()).sendRedirect(anyString());
    }

    protected void assertForward(String path) throws Exception {
        verify(request).getRequestDispatcher(eq(path));
        verify(dispatcher).forward(request, response);
    }

    protected void assertNoForwardTo(String path) {
        verify(request, never()).getRequestDispatcher(eq(path));
    }

    protected void assertErrorAttributeSet() {
        assertNotNull(requestAttrs.get("error"), "Phai co attribute 'error'");
    }
}
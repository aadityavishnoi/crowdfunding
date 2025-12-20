<%@ include file="header.jsp" %>

    <div class="card" style="max-width: 400px; margin: 50px auto;">
        <h2 style="text-align: center; margin-bottom: 20px;">Login</h2>

        <form action="auth" method="post">
            <input type="hidden" name="action" value="login">

            <div class="form-group">
                <label>Email</label>
                <input type="email" name="email" class="form-control" required>
            </div>

            <div class="form-group">
                <label>Password</label>
                <input type="password" name="password" class="form-control" required>
            </div>

            <button type="submit" class="btn btn-primary" style="width: 100%;">Login</button>
        </form>

        <div style="text-align: center; margin-top: 15px;">
            <a href="register.jsp">Create an account</a>
        </div>

        <div style="margin-top: 20px; font-size: 0.8rem; color: #6b7280; text-align: center;">
            Demo: admin@platform.local / admin123<br>
            user@platform.local / user123
        </div>
    </div>

    <%@ include file="footer.jsp" %>
<%@ include file="header.jsp" %>

    <div class="card" style="max-width: 400px; margin: 50px auto;">
        <h2 style="text-align: center; margin-bottom: 20px;">Register</h2>

        <form action="auth" method="post">
            <input type="hidden" name="action" value="register">

            <div class="form-group">
                <label>Name</label>
                <input type="text" name="name" class="form-control" required>
            </div>

            <div class="form-group">
                <label>Email</label>
                <input type="email" name="email" class="form-control" required>
            </div>

            <div class="form-group">
                <label>Password</label>
                <input type="password" name="password" class="form-control" required>
            </div>

            <button type="submit" class="btn btn-primary" style="width: 100%;">Register</button>
        </form>

        <div style="text-align: center; margin-top: 15px;">
            <a href="index.jsp">Already have an account? Login</a>
        </div>
    </div>

    <%@ include file="footer.jsp" %>
<%@ include file="header.jsp" %>
    <%@ page import="com.crowdfunding.model.CampaignCategory" %>

        <div class="card" style="max-width: 600px; margin: 50px auto;">
            <h2 style="margin-bottom: 20px;">Start a Campaign</h2>

            <form action="create-campaign" method="post">
                <div class="form-group">
                    <label>Title</label>
                    <input type="text" name="title" class="form-control" required>
                </div>

                <div class="form-group">
                    <label>Category</label>
                    <select name="category" class="form-control">
                        <c:forEach items="<%= CampaignCategory.values() %>" var="cat">
                            <option value="${cat}">${cat.displayName}</option>
                        </c:forEach>
                    </select>
                </div>

                <div class="form-group">
                    <label>Goal Amount ($)</label>
                    <input type="number" name="goal" step="0.01" min="1" class="form-control" required>
                </div>

                <div class="form-group">
                    <label>Description</label>
                    <textarea name="description" class="form-control" rows="5" required></textarea>
                </div>

                <div style="display: flex; gap: 10px; margin-top: 20px;">
                    <button type="submit" class="btn btn-primary">Create Campaign</button>
                    <a href="dashboard" class="btn" style="background-color: #e5e7eb; color: #374151;">Cancel</a>
                </div>
            </form>
        </div>

        <%@ include file="footer.jsp" %>
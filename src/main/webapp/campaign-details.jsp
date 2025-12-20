<%@ include file="header.jsp" %>
    <%@ page import="com.crowdfunding.model.Admin" %>

        <div class="container" style="margin-top: 30px;">
            <div style="display: flex; gap: 30px;">
                <!-- Left Column: Campaign Info -->
                <div style="flex: 2;">
                    <div class="card">
                        <div
                            style="display: flex; justify-content: space-between; align-items: start; margin-bottom: 10px;">
                            <span
                                style="background: #e5e7eb; padding: 4px 12px; border-radius: 16px; font-size: 0.9rem;">
                                ${campaign.category.displayName}
                            </span>
                            <c:if test="${campaign.approved}">
                                <span style="color: #15803d; font-weight: bold;">✓ Approved</span>
                            </c:if>
                            <c:if test="${!campaign.approved}">
                                <span style="color: #ca8a04; font-weight: bold;">⏳ Pending Approval</span>
                            </c:if>
                        </div>

                        <h1>${campaign.title}</h1>

                        <div style="margin: 20px 0; line-height: 1.6; color: #374151;">
                            ${campaign.description}
                        </div>

                        <c:if test="${sessionScope.user.role() == 'Admin' && !campaign.approved}">
                            <form action="campaign" method="post"
                                style="margin-top: 20px; border-top: 1px solid #e5e7eb; padding-top: 20px;">
                                <input type="hidden" name="id" value="${campaign.id}">
                                <input type="hidden" name="action" value="approve">
                                <button type="submit" class="btn btn-success">✓ Approve Campaign</button>
                            </form>
                        </c:if>
                    </div>

                    <div class="card">
                        <h3>Recent Donations</h3>
                        <table>
                            <thead>
                                <tr>
                                    <th>User ID</th>
                                    <th>Amount</th>
                                    <th>Date</th>
                                </tr>
                            </thead>
                            <tbody>
                                <c:forEach items="${donations}" var="d">
                                    <tr>
                                        <td>User #${d.userId}</td>
                                        <td>$${d.amount}</td>
                                        <td>${d.time}</td>
                                    </tr>
                                </c:forEach>
                                <c:if test="${empty donations}">
                                    <tr>
                                        <td colspan="3" style="text-align: center; color: #6b7280;">No donations yet. Be
                                            the first!</td>
                                    </tr>
                                </c:if>
                            </tbody>
                        </table>
                    </div>
                </div>

                <!-- Right Column: Donation Box -->
                <div style="flex: 1;">
                    <div class="card" style="position: sticky; top: 20px;">
                        <div style="margin-bottom: 20px;">
                            <div style="font-size: 2rem; font-weight: bold; color: #111827;">$${campaign.funded}</div>
                            <div style="color: #6b7280;">raised of $${campaign.goal} goal</div>
                        </div>

                        <div
                            style="background: #e5e7eb; height: 10px; border-radius: 5px; overflow: hidden; margin-bottom: 20px;">
                            <div style="background: #3b82f6; height: 100%; width: ${campaign.percentComplete()}%;">
                            </div>
                        </div>

                        <form action="donate" method="post">
                            <input type="hidden" name="campaignId" value="${campaign.id}">
                            <div class="form-group">
                                <label>Enter Amount</label>
                                <div style="display: flex; align-items: center;">
                                    <span
                                        style="padding: 8px; background: #f3f4f6; border: 1px solid #d1d5db; border-right: none; border-radius: 4px 0 0 4px;">$</span>
                                    <input type="number" name="amount" step="0.01" min="1" class="form-control"
                                        style="border-radius: 0 4px 4px 0;" required>
                                </div>
                            </div>
                            <button type="submit" class="btn btn-success"
                                style="width: 100%; font-size: 1.1rem; padding: 12px;">Donate Now</button>
                        </form>
                    </div>
                </div>
            </div>
        </div>

        <%@ include file="footer.jsp" %>
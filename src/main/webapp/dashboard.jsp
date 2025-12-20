<%@ include file="header.jsp" %>

    <div class="container" style="margin-top: 30px;">
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 20px;">
            <h2>Campaigns</h2>
            <a href="create-campaign.jsp" class="btn btn-primary">Start a Campaign</a>
        </div>

        <div style="display: grid; grid-template-columns: repeat(auto-fill, minmax(300px, 1fr)); gap: 20px;">
            <c:forEach items="${campaigns}" var="c">
                <div class="card">
                    <div style="display: flex; justify-content: space-between; align-items: start;">
                        <span style="background: #e5e7eb; padding: 2px 8px; border-radius: 12px; font-size: 0.8rem;">
                            ${c.category.displayName}
                        </span>
                        <c:if test="${c.approved}">
                            <span style="color: #15803d; font-size: 0.8rem;">✓ Approved</span>
                        </c:if>
                        <c:if test="${!c.approved}">
                            <span style="color: #ca8a04; font-size: 0.8rem;">⏳ Pending</span>
                        </c:if>
                    </div>

                    <h3 style="margin: 10px 0;">${c.title}</h3>
                    <p style="color: #6b7280; font-size: 0.9rem; height: 40px; overflow: hidden;">
                        ${c.description}
                    </p>

                    <div style="margin: 15px 0;">
                        <div
                            style="display: flex; justify-content: space-between; font-size: 0.9rem; margin-bottom: 5px;">
                            <span>$${c.funded} raised</span>
                            <span>${String.format("%.1f", c.percentComplete())}%</span>
                        </div>
                        <div style="background: #e5e7eb; height: 8px; border-radius: 4px; overflow: hidden;">
                            <div style="background: #3b82f6; height: 100%; width: ${c.percentComplete()}%;"></div>
                        </div>
                        <div style="text-align: right; font-size: 0.8rem; color: #6b7280; margin-top: 2px;">
                            Goal: $${c.goal}
                        </div>
                    </div>

                    <a href="campaign?id=${c.id}" class="btn btn-primary"
                        style="width: 100%; text-align: center; box-sizing: border-box;">
                        View Details
                    </a>
                </div>
            </c:forEach>
        </div>
    </div>

    <%@ include file="footer.jsp" %>
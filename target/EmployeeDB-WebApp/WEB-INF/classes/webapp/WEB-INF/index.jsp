<!DOCTYPE html>
<html>
<head>
    <title>Welcome</title>
</head>
<body>
<h2>Employee Management System</h2>

<p><a href="employees">View All Employees</a></p>

<h3>Search for an Employee</h3>
<form action="employees" method="get">

    <label for="empIdInput">Enter Employee ID: </label>
    <input type="text" name="empId" id="empIdInput">

    <input type="submit" value="Search">
</form>
</body>
</html>
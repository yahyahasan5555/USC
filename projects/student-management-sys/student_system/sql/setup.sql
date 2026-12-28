-- Run this whole file once in SQL Server Management Studio (SSMS)
create database student_system;
go
use student_system;
go

create table departments(
    d_no    int          primary key,
    d_name  varchar(30)  not null unique
);

create table students(
    st_id   int          primary key,
    f_name  varchar(15)  not null,
    l_name  varchar(15)  not null,
    gender  char         not null check(gender in ('m','f')),
    b_date  date         not null,
    email   varchar(50)  not null unique check(email like '%_@_%'),
    d_no    int          not null references departments(d_no),
    gpa     decimal(3,2) check(gpa between 0 and 4)
);

create table instructors(
    i_id    int          primary key,
    f_name  varchar(15)  not null,
    l_name  varchar(15)  not null,
    email   varchar(50)  not null unique check(email like '%_@_%'),
    d_no    int          not null references departments(d_no)
);

create table courses(
    c_code        varchar(10) primary key,
    c_name        varchar(40) not null unique,
    credit_hours  int         not null check(credit_hours between 1 and 6),
    d_no          int         not null references departments(d_no),
    i_id          int         references instructors(i_id) on delete set null
);

-- for the login screen
create table users(
    username  varchar(20) primary key,
    password  varchar(20) collate Latin1_General_CS_AS not null   -- CS = case sensitive
);

insert into users(username, password) values ('admin', 'admin123');

insert into departments(d_no, d_name) values (1,'cs'), (2,'is'), (3,'ai');
go

-- the account that the Java program uses to connect
create login javaapp with password = 'Student@123';
create user javaapp for login javaapp;
alter role db_datareader add member javaapp;
alter role db_datawriter add member javaapp;
go

use student_system;
go

-- -- instructors first, because courses point to them
-- insert into instructors(i_id, f_name, l_name, email, d_no) values
--     (101, 'Mona',  'Adel',   'mona.adel@uni.edu',    1),
--     (102, 'Karim', 'Samir',  'karim.samir@uni.edu',  1),
--     (103, 'Heba',  'Nabil',  'heba.nabil@uni.edu',   2),
--     (104, 'Omar',  'Fathy',  'omar.fathy@uni.edu',   3);

-- insert into courses(c_code, c_name, credit_hours, d_no, i_id) values
--     ('CS101', 'Databases',           3, 1, 101),
--     ('CS102', 'Java Programming',    3, 1, 102),
--     ('IS201', 'System Analysis',     3, 2, 103),
--     ('AI301', 'Machine Learning',    4, 3, 104),
--     ('AI302', 'Computer Vision',     3, 3, null);   -- no instructor yet

-- insert into students(st_id, f_name, l_name, gender, b_date, email, d_no, gpa) values
--     (2001, 'Ahmed',   'Ali',     'm', '2005-03-25', 'ahmed.ali@uni.edu',     1, 3.40),
--     (2002, 'Sara',    'Hassan',  'f', '2004-11-02', 'sara.hassan@uni.edu',   3, 3.85),
--     (2003, 'Youssef', 'Mahmoud', 'm', '2005-07-14', 'youssef.m@uni.edu',     2, 2.70),
--     (2004, 'Nour',    'Ibrahim', 'f', '2006-01-09', 'nour.ibrahim@uni.edu',  1, 3.10),
--     (2005, 'Mariam',  'Tarek',   'f', '2005-09-30', 'mariam.tarek@uni.edu',  3, 3.60),
--     (2006, 'Mostafa', 'Gamal',   'm', '2004-05-18', 'mostafa.gamal@uni.edu', 2, null);  -- no GPA yet
-- go
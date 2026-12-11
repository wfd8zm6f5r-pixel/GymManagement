
drop database if exists gymdb;
     create database gymdb;
            use gymdb;

create table instructor (

    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    phone VARCHAR(20) NOT NULL
);

create table workout_class (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    weekday VARCHAR(20) NOT NULL,
    start_time TIME NOT NULL,
    max_spots INT NOT NULL CHECK (max_spots > 0),
    instructor_id INT NOT NULL,
    FOREIGN KEY (instructor_id) REFERENCES instructor(id)

);

show tables;

insert into instructor (name, phone)
values
    ('Johan Andersson', '0702867721'),
    ('Amanda Lind', '0709653488'),
    ('Yosef Nilsson', '0700100097');

select * from instructor;

insert into workout_class
(name, weekday, start_time, max_spots, instructor_id)
values
    ('Yoga', 'Monday', '09:00', 15, 1),
    ('Spinning', 'Monday', '17:00', 20, 2),
    ('Pilates', 'Wednesday', '10:00', 12, 1),
    ('Boxing', 'Friday', '18:30', 16, 2);

select * from workout_class;

create table member (
    id INT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE
);

create table booking (
    member_id INT NOT NULL,
    workout_class_id INT NOT NULL,
    PRIMARY KEY (member_id, workout_class_id),
    FOREIGN KEY (member_id) REFERENCES member(id),
    FOREIGN KEY (workout_class_id) REFERENCES workout_class(id)
);

insert into member (name, email)
values
    ('Erik Larsson', 'erik@example.com'),
    ('Sara Lindberg', 'sara@example.com'),
    ('Adam Karlsson', 'adam@example.com');

select * from member;

insert into booking (member_id, workout_class_id)
values
    (1,1),
    (1,2),
    (2, 1),
    (2, 3),
    (3, 2),
    (3, 4);

select * from booking;


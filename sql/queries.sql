-- 3.1 List Monday classes ordered by start time

select *
from workout_class
where weekday = 'Monday'
order by start_time ASC;

-- 3.2 List classes with their instructor names

select workout_class.name,
       instructor.name AS instructor_name
from workout_class
join instructor
on workout_class.instructor_id = instructor.id;

-- 3.3 Count classes per instructor

select instructor.name,
       COUNT(workout_class.id) AS class_count
from instructor
left join workout_class
on instructor.id = workout_class.instructor_id
group by instructor_id, instructor.name;

-- 3.4 Instructors without classes

select instructor.name
from instructor
left join workout_class
on instructor.id = workout_class.instructor_id
where workout_class.id IS NULL;

-- 8. Count bookings per workout class

select workout_class.name,
       COUNT(booking.member_id) AS booking_count
from workout_class
left join booking
on workout_class.id = booking.workout_class_id
group by workout_class.id, workout_class.name;
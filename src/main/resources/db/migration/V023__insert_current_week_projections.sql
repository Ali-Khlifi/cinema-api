-- Practice week for the cinema assistant: 2026-12-28 to 2027-01-03.
-- Old 2023 projections stay in place because reservations may reference them.
-- Films 5 to 12 come from the TMDB import and already have a real description.

INSERT INTO film_projection (projection_date, room_id, film_id, start_time, end_time, max_projections)
SELECT
    days.projection_date,
    slots.room_id,
    slots.film_id,
    slots.start_time,
    (slots.start_time + (film.duration * INTERVAL '1 minute'))::time,
    0
FROM (VALUES
    (DATE '2026-12-28'),
    (DATE '2026-12-29'),
    (DATE '2026-12-30'),
    (DATE '2026-12-31'),
    (DATE '2027-01-01'),
    (DATE '2027-01-02'),
    (DATE '2027-01-03')
) AS days(projection_date)
CROSS JOIN (VALUES
    (1, 5,  TIME '15:00'),
    (1, 7,  TIME '18:30'),
    (3, 6,  TIME '16:00'),
    (3, 8,  TIME '19:00'),
    (2, 9,  TIME '15:30'),
    (2, 10, TIME '19:30'),
    (4, 11, TIME '17:00'),
    (4, 12, TIME '20:00')
) AS slots(room_id, film_id, start_time)
JOIN film ON film.id = slots.film_id
WHERE NOT EXISTS (
    SELECT 1
    FROM film_projection existing
    WHERE existing.film_id = slots.film_id
      AND existing.room_id = slots.room_id
      AND existing.projection_date = days.projection_date
      AND existing.start_time = slots.start_time
);

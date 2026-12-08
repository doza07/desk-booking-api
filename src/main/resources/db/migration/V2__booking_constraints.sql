create extension if not exists btree_gist;

alter table booking
    add constraint booking_time_check
        check (start_time < end_time);

alter table booking
    add constraint booking_no_overlap exclude using gist (
        desk_id with =,
        tstzrange(start_time, end_time, '[)') with &&
    );
DECLARE
    v_garage_id GARAGE.GARAGE_ID%TYPE;
    v_floor_id FLOOR.FLOOR_ID%TYPE;
    v_bay_id BAY.BAY_ID%TYPE;
BEGIN
    INSERT INTO GARAGE (GARAGE_CODE, GARAGE_NAME, ADDRESS, CITY, STATUS, CREATED_AT, UPDATED_AT)
    VALUES ('CENTRAL', 'Central Garage', '1 Main Street', 'Seattle', 'ACTIVE', SYSTIMESTAMP, SYSTIMESTAMP)
    RETURNING GARAGE_ID INTO v_garage_id;

    INSERT INTO FLOOR (GARAGE_ID, FLOOR_NUMBER, FLOOR_NAME)
    VALUES (v_garage_id, 1, 'Floor 1')
    RETURNING FLOOR_ID INTO v_floor_id;

    FOR bay_index IN 1..2 LOOP
        INSERT INTO BAY (FLOOR_ID, BAY_NAME)
        VALUES (v_floor_id, CASE bay_index WHEN 1 THEN 'A' ELSE 'B' END)
        RETURNING BAY_ID INTO v_bay_id;

        FOR spot_index IN 1..5 LOOP
            INSERT INTO PARKING_SPOT (BAY_ID, SPOT_NUMBER, STATUS)
            VALUES (v_bay_id, LPAD(TO_CHAR(spot_index), 2, '0'), 'AVAILABLE');
        END LOOP;
    END LOOP;
END;
/

-- =====================================================
-- HOSTEL MANAGEMENT SYSTEM - DATABASE SCHEMA
-- =====================================================
-- Authors: Azizullah Abbasi
-- Database: MySQL 8.0+ / PostgreSQL 12+
-- =====================================================

-- Drop existing database if exists
DROP DATABASE IF EXISTS hostel_management;
CREATE DATABASE hostel_management;
USE hostel_management;

-- =====================================================
-- TABLE: Room
-- Stores room information with capacity constraints
-- =====================================================
CREATE TABLE Room (
    room_no INT PRIMARY KEY,
    capacity INT DEFAULT 3 CHECK (capacity = 3),
    current_occupancy INT DEFAULT 0 CHECK (current_occupancy >= 0 AND current_occupancy <= 3),
    status ENUM('Available', 'Partial', 'Full') DEFAULT 'Available',
    floor_no INT NOT NULL,
    room_type VARCHAR(50) DEFAULT 'Standard',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- =====================================================
-- TABLE: Student
-- Stores student registration and personal information
-- =====================================================
CREATE TABLE Student (
    student_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    department VARCHAR(100) NOT NULL,
    contact VARCHAR(15) NOT NULL UNIQUE,
    email VARCHAR(100) NOT NULL UNIQUE,
    room_no INT,
    admission_date DATE DEFAULT (CURRENT_DATE),
    status ENUM('Active', 'Inactive', 'Graduated') DEFAULT 'Active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (room_no) REFERENCES Room(room_no) ON DELETE SET NULL ON UPDATE CASCADE
);

-- =====================================================
-- TABLE: Staff
-- Stores staff and warden information
-- =====================================================
CREATE TABLE Staff (
    staff_id INT PRIMARY KEY AUTO_INCREMENT,
    name VARCHAR(100) NOT NULL,
    role ENUM('Warden', 'Maintenance', 'Security', 'Admin') NOT NULL,
    contact VARCHAR(15) NOT NULL UNIQUE,
    email VARCHAR(100) UNIQUE,
    shift_timing VARCHAR(50),
    salary DECIMAL(10, 2),
    hire_date DATE DEFAULT (CURRENT_DATE),
    status ENUM('Active', 'Inactive') DEFAULT 'Active',
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- =====================================================
-- TABLE: Fee
-- Tracks monthly fee payments for each student
-- =====================================================
CREATE TABLE Fee (
    fee_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    amount DECIMAL(10, 2) NOT NULL CHECK (amount > 0),
    fee_month VARCHAR(20) NOT NULL,
    fee_year INT NOT NULL,
    payment_date DATE,
    due_date DATE NOT NULL,
    status ENUM('Pending', 'Paid', 'Overdue') DEFAULT 'Pending',
    payment_method ENUM('Cash', 'Card', 'Online', 'Bank Transfer'),
    receipt_no VARCHAR(50) UNIQUE,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES Student(student_id) ON DELETE CASCADE ON UPDATE CASCADE,
    UNIQUE KEY unique_student_month (student_id, fee_month, fee_year)
);

-- =====================================================
-- TABLE: Complaint
-- Logs student complaints and tracks resolution
-- =====================================================
CREATE TABLE Complaint (
    complaint_id INT PRIMARY KEY AUTO_INCREMENT,
    student_id INT NOT NULL,
    assigned_staff_id INT,
    complaint_type ENUM('Maintenance', 'Electrical', 'Plumbing', 'Cleanliness', 'Security', 'Other') NOT NULL,
    description TEXT NOT NULL,
    priority ENUM('Low', 'Medium', 'High', 'Critical') DEFAULT 'Medium',
    status ENUM('Open', 'In Progress', 'Resolved', 'Closed') DEFAULT 'Open',
    complaint_date TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    resolution_date TIMESTAMP NULL,
    resolution_notes TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    FOREIGN KEY (student_id) REFERENCES Student(student_id) ON DELETE CASCADE ON UPDATE CASCADE,
    FOREIGN KEY (assigned_staff_id) REFERENCES Staff(staff_id) ON DELETE SET NULL ON UPDATE CASCADE
);

-- =====================================================
-- INDEXES for Performance Optimization
-- =====================================================
CREATE INDEX idx_student_room ON Student(room_no);
CREATE INDEX idx_student_status ON Student(status);
CREATE INDEX idx_fee_student ON Fee(student_id);
CREATE INDEX idx_fee_status ON Fee(status);
CREATE INDEX idx_fee_month_year ON Fee(fee_month, fee_year);
CREATE INDEX idx_complaint_student ON Complaint(student_id);
CREATE INDEX idx_complaint_staff ON Complaint(assigned_staff_id);
CREATE INDEX idx_complaint_status ON Complaint(status);

-- =====================================================
-- TRIGGERS
-- =====================================================

-- Trigger to update room status and occupancy when student is allocated
DELIMITER //

CREATE TRIGGER after_student_room_allocation
AFTER UPDATE ON Student
FOR EACH ROW
BEGIN
    IF NEW.room_no IS NOT NULL AND (OLD.room_no IS NULL OR OLD.room_no != NEW.room_no) THEN
        -- Increment occupancy for new room
        UPDATE Room 
        SET current_occupancy = current_occupancy + 1,
            status = CASE 
                WHEN current_occupancy + 1 >= 3 THEN 'Full'
                WHEN current_occupancy + 1 > 0 THEN 'Partial'
                ELSE 'Available'
            END
        WHERE room_no = NEW.room_no;
        
        -- Decrement occupancy for old room if exists
        IF OLD.room_no IS NOT NULL THEN
            UPDATE Room 
            SET current_occupancy = current_occupancy - 1,
                status = CASE 
                    WHEN current_occupancy - 1 >= 3 THEN 'Full'
                    WHEN current_occupancy - 1 > 0 THEN 'Partial'
                    ELSE 'Available'
                END
            WHERE room_no = OLD.room_no;
        END IF;
    END IF;
END//

CREATE TRIGGER after_student_room_deallocation
AFTER UPDATE ON Student
FOR EACH ROW
BEGIN
    IF OLD.room_no IS NOT NULL AND NEW.room_no IS NULL THEN
        -- Decrement occupancy when student leaves room
        UPDATE Room 
        SET current_occupancy = current_occupancy - 1,
            status = CASE 
                WHEN current_occupancy - 1 >= 3 THEN 'Full'
                WHEN current_occupancy - 1 > 0 THEN 'Partial'
                ELSE 'Available'
            END
        WHERE room_no = OLD.room_no;
    END IF;
END//

CREATE TRIGGER after_student_insert
AFTER INSERT ON Student
FOR EACH ROW
BEGIN
    IF NEW.room_no IS NOT NULL THEN
        UPDATE Room 
        SET current_occupancy = current_occupancy + 1,
            status = CASE 
                WHEN current_occupancy + 1 >= 3 THEN 'Full'
                WHEN current_occupancy + 1 > 0 THEN 'Partial'
                ELSE 'Available'
            END
        WHERE room_no = NEW.room_no;
    END IF;
END//

CREATE TRIGGER after_student_delete
AFTER DELETE ON Student
FOR EACH ROW
BEGIN
    IF OLD.room_no IS NOT NULL THEN
        UPDATE Room 
        SET current_occupancy = current_occupancy - 1,
            status = CASE 
                WHEN current_occupancy - 1 >= 3 THEN 'Full'
                WHEN current_occupancy - 1 > 0 THEN 'Partial'
                ELSE 'Available'
            END
        WHERE room_no = OLD.room_no;
    END IF;
END//

-- Trigger to update fee status based on due date
CREATE TRIGGER before_fee_insert
BEFORE INSERT ON Fee
FOR EACH ROW
BEGIN
    IF NEW.payment_date IS NULL AND NEW.due_date < CURDATE() THEN
        SET NEW.status = 'Overdue';
    END IF;
END//

DELIMITER ;

-- =====================================================
-- SAMPLE DATA INSERTION
-- =====================================================

-- Insert Rooms (30 rooms across 3 floors)
INSERT INTO Room (room_no, capacity, current_occupancy, status, floor_no) VALUES
(101, 3, 0, 'Available', 1),
(102, 3, 0, 'Available', 1),
(103, 3, 0, 'Available', 1),
(104, 3, 0, 'Available', 1),
(105, 3, 0, 'Available', 1),
(106, 3, 0, 'Available', 1),
(107, 3, 0, 'Available', 1),
(108, 3, 0, 'Available', 1),
(109, 3, 0, 'Available', 1),
(110, 3, 0, 'Available', 1),
(201, 3, 0, 'Available', 2),
(202, 3, 0, 'Available', 2),
(203, 3, 0, 'Available', 2),
(204, 3, 0, 'Available', 2),
(205, 3, 0, 'Available', 2),
(206, 3, 0, 'Available', 2),
(207, 3, 0, 'Available', 2),
(208, 3, 0, 'Available', 2),
(209, 3, 0, 'Available', 2),
(210, 3, 0, 'Available', 2),
(301, 3, 0, 'Available', 3),
(302, 3, 0, 'Available', 3),
(303, 3, 0, 'Available', 3),
(304, 3, 0, 'Available', 3),
(305, 3, 0, 'Available', 3),
(306, 3, 0, 'Available', 3),
(307, 3, 0, 'Available', 3),
(308, 3, 0, 'Available', 3),
(309, 3, 0, 'Available', 3),
(310, 3, 0, 'Available', 3);

-- Insert Staff
INSERT INTO Staff (name, role, contact, email, shift_timing, salary) VALUES
('Ahmed Hassan', 'Warden', '0300-1234567', 'warden@hostel.edu.pk', 'Full Time', 50000.00),
('Muhammad Ali', 'Maintenance', '0301-2345678', 'maintenance1@hostel.edu.pk', 'Morning', 35000.00),
('Fatima Khan', 'Admin', '0302-3456789', 'admin@hostel.edu.pk', 'Full Time', 40000.00),
('Bilal Ahmed', 'Security', '0303-4567890', 'security1@hostel.edu.pk', 'Night', 30000.00),
('Sana Malik', 'Maintenance', '0304-5678901', 'maintenance2@hostel.edu.pk', 'Evening', 35000.00);

-- Insert Sample Students
INSERT INTO Student (name, department, contact, email, room_no) VALUES
('Sadaqat Ali', 'Computer Science', '0321-1111111', 'sadaqat@student.edu.pk', 101),
('Azizullah Abbasi', 'Software Engineering', '0321-2222222', 'azizullah@student.edu.pk', 101),
('Hassan Raza', 'Computer Science', '0321-3333333', 'hassan@student.edu.pk', 101),
('Usman Khan', 'Electrical Engineering', '0321-4444444', 'usman@student.edu.pk', 102),
('Talha Ahmed', 'Mechanical Engineering', '0321-5555555', 'talha@student.edu.pk', 102),
('Zain Abbas', 'Computer Science', '0321-6666666', 'zain@student.edu.pk', 103),
('Hamza Ali', 'Civil Engineering', '0321-7777777', 'hamza@student.edu.pk', 103),
('Faisal Hussain', 'Software Engineering', '0321-8888888', 'faisal@student.edu.pk', 104);

-- Insert Fee Records
INSERT INTO Fee (student_id, amount, fee_month, fee_year, due_date, status) VALUES
(1, 15000.00, 'January', 2026, '2026-01-15', 'Paid'),
(1, 15000.00, 'February', 2026, '2026-02-15', 'Paid'),
(1, 15000.00, 'March', 2026, '2026-03-15', 'Paid'),
(1, 15000.00, 'April', 2026, '2026-04-15', 'Pending'),
(2, 15000.00, 'January', 2026, '2026-01-15', 'Paid'),
(2, 15000.00, 'February', 2026, '2026-02-15', 'Paid'),
(2, 15000.00, 'March', 2026, '2026-03-15', 'Overdue'),
(3, 15000.00, 'January', 2026, '2026-01-15', 'Paid'),
(3, 15000.00, 'April', 2026, '2026-04-15', 'Pending'),
(4, 15000.00, 'April', 2026, '2026-04-15', 'Pending');

-- Insert Sample Complaints
INSERT INTO Complaint (student_id, assigned_staff_id, complaint_type, description, priority, status) VALUES
(1, 2, 'Electrical', 'Light not working in room 101', 'High', 'In Progress'),
(2, 2, 'Plumbing', 'Tap leaking in washroom', 'Medium', 'Open'),
(3, 5, 'Cleanliness', 'Washroom needs cleaning', 'Low', 'Resolved'),
(4, 2, 'Maintenance', 'Door lock broken', 'High', 'Open'),
(6, 2, 'Electrical', 'Fan making noise', 'Medium', 'In Progress');

-- =====================================================
-- USEFUL VIEWS
-- =====================================================

-- View: Student Details with Room Info
CREATE VIEW student_room_details AS
SELECT 
    s.student_id,
    s.name AS student_name,
    s.department,
    s.contact,
    s.email,
    s.status AS student_status,
    r.room_no,
    r.floor_no,
    r.current_occupancy,
    r.status AS room_status
FROM Student s
LEFT JOIN Room r ON s.room_no = r.room_no;

-- View: Fee Summary by Student
CREATE VIEW student_fee_summary AS
SELECT 
    s.student_id,
    s.name,
    COUNT(f.fee_id) AS total_fees,
    SUM(CASE WHEN f.status = 'Paid' THEN f.amount ELSE 0 END) AS paid_amount,
    SUM(CASE WHEN f.status = 'Pending' THEN f.amount ELSE 0 END) AS pending_amount,
    SUM(CASE WHEN f.status = 'Overdue' THEN f.amount ELSE 0 END) AS overdue_amount
FROM Student s
LEFT JOIN Fee f ON s.student_id = f.student_id
GROUP BY s.student_id, s.name;

-- View: Open Complaints Dashboard
CREATE VIEW open_complaints_dashboard AS
SELECT 
    c.complaint_id,
    s.name AS student_name,
    s.contact AS student_contact,
    st.name AS assigned_staff,
    c.complaint_type,
    c.description,
    c.priority,
    c.status,
    c.complaint_date,
    DATEDIFF(NOW(), c.complaint_date) AS days_open
FROM Complaint c
JOIN Student s ON c.student_id = s.student_id
LEFT JOIN Staff st ON c.assigned_staff_id = st.staff_id
WHERE c.status IN ('Open', 'In Progress');

-- =====================================================
-- STORED PROCEDURES
-- =====================================================

DELIMITER //

-- Procedure to allocate room to student
CREATE PROCEDURE allocate_room(
    IN p_student_id INT,
    IN p_room_no INT
)
BEGIN
    DECLARE room_occupancy INT;
    DECLARE room_capacity INT;
    
    -- Check room availability
    SELECT current_occupancy, capacity 
    INTO room_occupancy, room_capacity
    FROM Room 
    WHERE room_no = p_room_no;
    
    IF room_occupancy < room_capacity THEN
        UPDATE Student 
        SET room_no = p_room_no 
        WHERE student_id = p_student_id;
        
        SELECT 'Room allocated successfully' AS message;
    ELSE
        SELECT 'Room is full. Cannot allocate.' AS message;
    END IF;
END//

-- Procedure to generate monthly fees for all students
CREATE PROCEDURE generate_monthly_fees(
    IN p_month VARCHAR(20),
    IN p_year INT,
    IN p_amount DECIMAL(10, 2),
    IN p_due_date DATE
)
BEGIN
    INSERT INTO Fee (student_id, amount, fee_month, fee_year, due_date, status)
    SELECT 
        student_id,
        p_amount,
        p_month,
        p_year,
        p_due_date,
        'Pending'
    FROM Student
    WHERE status = 'Active'
    AND student_id NOT IN (
        SELECT student_id 
        FROM Fee 
        WHERE fee_month = p_month AND fee_year = p_year
    );
    
    SELECT CONCAT(ROW_COUNT(), ' fee records generated') AS message;
END//

DELIMITER ;

-- =====================================================
-- GRANT PERMISSIONS (Optional - for production)
-- =====================================================
-- CREATE USER 'hostel_admin'@'localhost' IDENTIFIED BY 'SecurePassword123!';
-- GRANT ALL PRIVILEGES ON hostel_management.* TO 'hostel_admin'@'localhost';
-- FLUSH PRIVILEGES;

SELECT 'Database schema created successfully!' AS status;
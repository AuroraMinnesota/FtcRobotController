package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;
import com.qualcomm.robotcore.util.Range;
import org.firstinspires.ftc.robotcore.external.navigation.AngleUnit;

@TeleOp(name = "FieldOrientedDrive_v1", group = "TeleOp")
public class FieldOrientedDrive_v1 extends LinearOpMode {

    private final ElapsedTime time = new ElapsedTime();

    double forward;
    double strafe;
    double rotate;
    double frontLeftPower;
    double frontRightPower;
    double backRightPower;
    double backLeftPower;
    double maxPower = 1.0;
    double maxSpeed = 1.0; //Variable

    DcMotor frontRightDrive, frontLeftDrive, backRightDrive, backLeftDrive;
    IMU imu;

    //Starting Alliance
    private static final Alliance ALLIANCE = Alliance.RED; //Variable

    private enum Alliance {
        RED(0.0), //Variable
        BLUE(Math.PI);

        final double headingOffsetRadians;

        Alliance(double offset) {
            this.headingOffsetRadians = offset;
        }
    }

    private boolean fieldOriented = false; //Don't Change
    private boolean startButtonWasPressed = false; //Don't Change

    @Override
    public void runOpMode() {

        frontRightDrive = hardwareMap.get(DcMotor.class, "frontright"); //Variable
        frontLeftDrive = hardwareMap.get(DcMotor.class, "frontleft"); //Variable
        backRightDrive = hardwareMap.get(DcMotor.class, "backright"); //Variable
        backLeftDrive = hardwareMap.get(DcMotor.class, "backleft"); //Variable

        backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        frontLeftDrive.setDirection(DcMotor.Direction.REVERSE);

//        frontRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
//        frontLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
//        backRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
//        backLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        imu = hardwareMap.get(IMU.class, "imu"); //Variable

        RevHubOrientationOnRobot.LogoFacingDirection logoDirection =
                RevHubOrientationOnRobot.LogoFacingDirection.UP; //Variable
        RevHubOrientationOnRobot.UsbFacingDirection usbDirection =
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD; //Variable

        RevHubOrientationOnRobot orientationOnRobot = new
                RevHubOrientationOnRobot(logoDirection, usbDirection);
        imu.initialize(new IMU.Parameters(orientationOnRobot));

        waitForStart();
        time.reset();

        while (opModeIsActive()) {
            // FOD Toggle
            // Toggle mode with START button
            boolean startPressedNow = gamepad1.start || gamepad2.start;
            if (startPressedNow && !startButtonWasPressed) {
                fieldOriented = !fieldOriented;
            }
            startButtonWasPressed = startPressedNow;

            forward = -(gamepad1.left_stick_y + gamepad2.left_stick_y);
            strafe = (gamepad1.left_stick_x + gamepad2.left_stick_x);
            rotate = (gamepad1.right_stick_x + gamepad2.right_stick_x);

            forward = Range.clip(forward, -1.0, 1.0);
            strafe = Range.clip(strafe, -1.0, 1.0);
            rotate = Range.clip(rotate, -1.0, 1.0);

            if (fieldOriented) {
                double botHeading = imu.getRobotYawPitchRollAngles().getYaw(AngleUnit.RADIANS)
                        + ALLIANCE.headingOffsetRadians;

                double rotStrafe = strafe * Math.cos(-botHeading) - forward * Math.sin(-botHeading);
                double rotForward = strafe * Math.sin(-botHeading) + forward * Math.cos(-botHeading);

                strafe = rotStrafe;
                forward = rotForward;
            }

            frontLeftPower = forward + strafe + rotate;
            frontRightPower = forward - strafe - rotate;
            backRightPower = forward + strafe - rotate;
            backLeftPower = forward - strafe + rotate;

            maxPower = 1.0;
            maxPower = Math.max(maxPower, Math.abs(frontLeftPower));
            maxPower = Math.max(maxPower, Math.abs(frontRightPower));
            maxPower = Math.max(maxPower, Math.abs(backRightPower));
            maxPower = Math.max(maxPower, Math.abs(backLeftPower));

            frontLeftDrive.setPower(maxSpeed * (frontLeftPower / maxPower));
            frontRightDrive.setPower(maxSpeed * (frontRightPower / maxPower));
            backLeftDrive.setPower(maxSpeed * (backLeftPower / maxPower));
            backRightDrive.setPower(maxSpeed * (backRightPower / maxPower));

            telemetry.addData(">>Mode", fieldOriented ? "Field-Oriented" : "Robot-Centric");
            telemetry.addData(">>Alliance", ALLIANCE);
            telemetry.addLine();
            telemetry.addData(">>Max Power", maxPower);
            telemetry.addData(">>Max Speed", maxSpeed);
            telemetry.addLine();
            telemetry.addData(">>Forward Power", forward);
            telemetry.addData(">>Rotate Power", rotate);
            telemetry.addData(">>Strafe Power", strafe);
            telemetry.addLine();

            if (gamepad1.x) {
                telemetry.addData(">>Front Right Port (c0)", frontRightDrive.getPortNumber());
                telemetry.addData(">>Front Left Port (c1)", frontLeftDrive.getPortNumber());
                telemetry.addData(">>Back Right Port (c2)", backRightDrive.getPortNumber());
                telemetry.addData(">>Back Left Port (c3)", backLeftDrive.getPortNumber());

                telemetry.addData(">>Front Right Direction", frontRightDrive.getDirection());
                telemetry.addData(">>Front Left Direction", frontLeftDrive.getDirection());
                telemetry.addData(">>Back Right Direction", backRightDrive.getDirection());
                telemetry.addData(">>Back Left Direction", backLeftDrive.getDirection());
            }

            telemetry.update();
        }
    }
}
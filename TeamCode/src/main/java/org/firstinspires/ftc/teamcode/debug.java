package org.firstinspires.ftc.teamcode;

import com.qualcomm.hardware.rev.RevHubOrientationOnRobot;
import com.qualcomm.robotcore.eventloop.opmode.LinearOpMode;
import com.qualcomm.robotcore.eventloop.opmode.TeleOp;
import com.qualcomm.robotcore.hardware.DcMotor;
import com.qualcomm.robotcore.hardware.IMU;
import com.qualcomm.robotcore.util.ElapsedTime;

@TeleOp(name = "Test Opmode 1", group = "Debug")
public class debug extends LinearOpMode {

    private final ElapsedTime Time = new ElapsedTime();
    double forward;
    double strafe;
    double rotate;
    double frontLeftPower = forward + strafe + rotate;
    double frontRightPower = forward - strafe - rotate;
    double backRightPower = forward + strafe - rotate;
    double backLeftPower = forward - strafe + rotate;
    double maxPower = 1.0;
    double maxSpeed = 1.0;  //Change

    DcMotor frontRightDrive, frontLeftDrive, backRightDrive, backLeftDrive;
    IMU imu;


    @Override
    public void runOpMode() {

        frontRightDrive = hardwareMap.get(DcMotor.class, "frontRightDrive");
        frontLeftDrive = hardwareMap.get(DcMotor.class, "frontLeftDrive");
        backRightDrive = hardwareMap.get(DcMotor.class, "backRightDrive");
        backLeftDrive = hardwareMap.get(DcMotor.class, "backLeftDrive");

        backLeftDrive.setDirection(DcMotor.Direction.REVERSE);
        frontLeftDrive.setDirection(DcMotor.Direction.REVERSE);

//        frontRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
//        frontLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
//        backRightDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);
//        backLeftDrive.setMode(DcMotor.RunMode.RUN_USING_ENCODER);

        imu = hardwareMap.get(IMU.class, "imu");
        
        RevHubOrientationOnRobot.LogoFacingDirection logoDirection =
                RevHubOrientationOnRobot.LogoFacingDirection.UP; //Change
        RevHubOrientationOnRobot.UsbFacingDirection usbDirection =
                RevHubOrientationOnRobot.UsbFacingDirection.FORWARD; //Change

        RevHubOrientationOnRobot orientationOnRobot = new
                RevHubOrientationOnRobot(logoDirection, usbDirection);
        imu.initialize(new IMU.Parameters(orientationOnRobot));

        waitForStart();
        Time.reset();

        while (opModeIsActive()) {

            forward = (gamepad1.left_stick_y);
            rotate = (gamepad1.right_stick_x);
            strafe = (gamepad1.left_stick_x);

            maxPower = Math.max(maxPower, Math.abs(frontLeftPower));
            maxPower = Math.max(maxPower, Math.abs(frontRightPower));
            maxPower = Math.max(maxPower, Math.abs(backRightPower));
            maxPower = Math.max(maxPower, Math.abs(backLeftPower));

            frontLeftDrive.setPower(maxSpeed * (frontLeftPower / maxPower));
            frontRightDrive.setPower(maxSpeed * (frontRightPower / maxPower));
            backLeftDrive.setPower(maxSpeed * (backLeftPower / maxPower));
            backRightDrive.setPower(maxSpeed * (backRightPower / maxPower));

            telemetry.addData(">>Max Power", maxPower);
            telemetry.addData(">>Max Speed", maxSpeed);
            telemetry.addLine();
            telemetry.addData(">>Drive Power", forward);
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
        }
    }
}
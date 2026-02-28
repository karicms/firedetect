package com.example.firedetect.entity;

import java.util.Arrays;

//云台和传感器分开的传感器数据

/**
 * 按自定义协议解析后的一帧传感器数据，
 * 包含 O₂、CO、H₂S、CH₄ 四种气体的浓度。
 */
public class SensorData1 {
    /** 氧气浓度（百分比，比如 20.8 表示 20.8%） */
    private double o2Concentration;
    /** 一氧化碳浓度（PPM） */
    private int coConcentration;
    /** 硫化氢浓度（PPM，比如 67.2 表示 67.2 PPM） */
    private double h2sConcentration;
    /** 甲烷浓度（PPM） */
    private int ch4Concentration;

    public SensorData1() { }

    public SensorData1(double o2Concentration, int coConcentration, double h2sConcentration, int ch4Concentration) {
        this.o2Concentration = o2Concentration;
        this.coConcentration = coConcentration;
        this.h2sConcentration = h2sConcentration;
        this.ch4Concentration = ch4Concentration;
    }

    public double getO2Concentration() {
        return o2Concentration;
    }

    public void setO2Concentration(double o2Concentration) {
        this.o2Concentration = o2Concentration;
    }

    public int getCoConcentration() {
        return coConcentration;
    }

    public void setCoConcentration(int coConcentration) {
        this.coConcentration = coConcentration;
    }

    public double getH2sConcentration() {
        return h2sConcentration;
    }

    public void setH2sConcentration(double h2sConcentration) {
        this.h2sConcentration = h2sConcentration;
    }

    public int getCh4Concentration() {
        return ch4Concentration;
    }

    public void setCh4Concentration(int ch4Concentration) {
        this.ch4Concentration = ch4Concentration;
    }

    @Override
    public String toString() {
        return String.format(
                "SensorData1{o2=%.1f%%, co=%dPPM, h2s=%.1fPPM, ch4=%dPPM}",
                o2Concentration, coConcentration, h2sConcentration, ch4Concentration
        );
    }
}

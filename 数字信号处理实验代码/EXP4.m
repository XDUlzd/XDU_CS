%% ==========================================================
%  数字信号处理实验：IIR 滤波器设计
% ==========================================================

clear; clc; close all;

%% --- 0. 信号生成 (相干采样) ---
% 为了保证 50, 200, 400Hz 都是整数个周期，取 N=300。
N_sample = 300; 

% === 信号 A: 正常采样 (fs = 1000 Hz) ===
fs_A = 1000;
t_A = (0:N_sample-1)/fs_A; % 时长0.3s (15个周期)
x_A = 1.0*sin(2*pi*50*t_A) + 0.5*sin(2*pi*200*t_A) + 0.3*sin(2*pi*400*t_A);

% === 信号 B: 混叠采样 (fs = 300 Hz) ===
fs_B = 300;
t_B = (0:N_sample-1)/fs_B; % 时长1.0s (50个周期)
x_B = 1.0*sin(2*pi*50*t_B) + 0.5*sin(2*pi*200*t_B) + 0.3*sin(2*pi*400*t_B);


%% --- 1. IIR 滤波器设计 (针对 fs=1000) ---
% 1. 巴特沃思 Low-Pass (50Hz)
[b1, a1] = butter(6, 100/(fs_A/2), 'low');

% 2. 切比雪夫 High-Pass (400Hz, 1dB ripple)
[b2, a2] = cheby1(6, 1, 300/(fs_A/2), 'high');

% 3. 椭圆 Band-Pass (200Hz, 0.5dB pass, 40dB stop)
[b3, a3] = ellip(4, 0.5, 40, [150 250]/(fs_A/2), 'bandpass');

% 4. 巴特沃思 Band-Stop (去200Hz)
[b4, a4] = butter(6, [150 250]/(fs_A/2), 'stop');


%% --- Figure 1: 滤波器频率响应 ---
figure('Name', 'Figure 1: IIR 滤波器频率响应', 'Color', 'w', 'Position', [50, 50, 1000, 700]);
titles_filt = {'A. Butterworth Low-Pass', 'B. Chebyshev High-Pass', 'C. Elliptic Band-Pass', 'D. Butterworth Band-Stop'};
coeffs_b = {b1, b2, b3, b4};
coeffs_a = {a1, a2, a3, a4};

for i = 1:4
    [H, W] = freqz(coeffs_b{i}, coeffs_a{i}, 1024, fs_A);
    
    % 幅频 (dB)
    subplot(4, 2, 2*i-1);
    plot(W, 20*log10(abs(H)), 'LineWidth', 1.5);
    grid on; ylim([-80 5]); xlim([0 fs_A/2]);
    ylabel('Mag (dB)'); title([titles_filt{i} ' (Mag)']);
    
    % 相频 
    subplot(4, 2, 2*i);
    plot(W, angle(H)*180/pi, 'r');
    grid on; xlim([0 fs_A/2]);
    ylabel('Phase (deg)'); title('Phase (Non-Linear)');
end


%% --- Figure 2: 正常信号滤波效果  ---
% 滤波
yA_1 = filter(b1, a1, x_A);
yA_2 = filter(b2, a2, x_A);
yA_3 = filter(b3, a3, x_A);
yA_4 = filter(b4, a4, x_A);

sigs_A = {x_A, yA_1, yA_2, yA_3, yA_4};
names_A = {'Original', 'LowPass (50Hz)', 'HighPass (400Hz)', 'BandPass (200Hz)', 'BandStop (No 200Hz)'};
cols = {'k', 'b', 'r', 'g', 'm'};

figure('Name', 'Figure 2: 正常信号 - 真实幅度谱', 'Color', 'w', 'Position', [100, 50, 1000, 800]);

for k = 1:5
    % 左边：时域
    subplot(5, 2, 2*k-1);
    plot(t_A(1:100), sigs_A{k}(1:100), cols{k}, 'LineWidth', 1);
    grid on; axis tight;
    title([names_A{k} ' (Time)']); ylabel('Amp');
    
    % 右边：频域 (相干采样)
    subplot(5, 2, 2*k);
    
    N_fft = 300; 
    X_k = fft(sigs_A{k}, N_fft);
    Mag = abs(X_k) * 2 / N_sample; % 真实幅度转换
    f_ax = (0:N_fft-1)*(fs_A/N_fft);
    
    % 画离散图
    stem(f_ax(1:floor(N_fft/2)), Mag(1:floor(N_fft/2)), ...
         cols{k}, 'Marker', '.', 'LineWidth', 1);
    
    grid on; xlim([0 fs_A/2]); ylim([0 1.2]);
    title('Spectrum (True Amp)');
    
    % 标注
    if k==1
        text(50, 1.0, '1.0');
        text(200, 0.5, '0.5');
        text(400, 0.3, '0.3');
    end
end


%% --- Figure 3: 混叠信号滤波效果 ---
% 针对混叠重设滤波器
[b1_B, a1_B] = butter(6, 80/(fs_B/2), 'low'); % 保留50
[b2_B, a2_B] = butter(6, 80/(fs_B/2), 'high'); % 保留100
[b3_B, a3_B] = ellip(4, 0.5, 40, [90 110]/(fs_B/2), 'bandpass'); % 取100
[b4_B, a4_B] = butter(6, [90 110]/(fs_B/2), 'stop'); % 去100

% 滤波
yB_1 = filter(b1_B, a1_B, x_B);
yB_2 = filter(b2_B, a2_B, x_B);
yB_3 = filter(b3_B, a3_B, x_B);
yB_4 = filter(b4_B, a4_B, x_B);

sigs_B = {x_B, yB_1, yB_2, yB_3, yB_4};
names_B = {'Aliased Orig', 'LP (Keep 50)', 'HP (Keep 100)', 'BP (Keep 100)', 'BS (Remove 100)'};

figure('Name', 'Figure 3: 混叠信号 - 真实幅度谱', 'Color', 'w', 'Position', [150, 50, 1000, 800]);

for k = 1:5
    % 左边：时域
    subplot(5, 2, 2*k-1);
    stem(sigs_B{k}(1:50), cols{k}, 'filled', 'MarkerSize', 3);
    grid on; axis tight;
    title([names_B{k} ' (Time)']); ylabel('Amp');
    
    % 右边：频域
    subplot(5, 2, 2*k);
    
    N_fft = 300;
    X_k = fft(sigs_B{k}, N_fft);
    Mag = abs(X_k) * 2 / N_sample;
    f_ax = (0:N_fft-1)*(fs_B/N_fft);
    
    stem(f_ax(1:floor(N_fft/2)), Mag(1:floor(N_fft/2)), ...
         cols{k}, 'Marker', '.', 'LineWidth', 1);
         
    grid on; xlim([0 fs_B/2]); ylim([0 1.2]);
    title('Spectrum (True Amp)');
    
    if k==1
        text(50, 1.0, '1.0');
        text(100, Mag(101), sprintf('%.2f (Fake)', Mag(101))); % 显示混叠后的幅度
    end
end
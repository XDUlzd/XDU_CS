%% ==========================================================
%  数字信号处理实验：FIR 滤波器设计
% ==========================================================

clear; clc; close all;

%% --- 0. 信号生成 ---
% 50Hz周期0.02s。
N_sample = 300; % 采样点数设为300

% === 信号 A: 正常采样 (fs = 1000 Hz) ===
fs_A = 1000;
% 时长 = 300/1000 = 0.3s (是0.02s的15倍，整数周期)
t_A = (0:N_sample-1)/fs_A;
x_A = 1.0*sin(2*pi*50*t_A) + 0.5*sin(2*pi*200*t_A) + 0.3*sin(2*pi*400*t_A);

% === 信号 B: 混叠采样 (fs = 300 Hz) ===
fs_B = 300;
% 时长 = 300/300 = 1.0s (是0.02s的50倍，整数周期)
t_B = (0:N_sample-1)/fs_B;
x_B = 1.0*sin(2*pi*50*t_B) + 0.5*sin(2*pi*200*t_B) + 0.3*sin(2*pi*400*t_B);


%% --- 1. FIR 滤波器设计  ---
N_order = 50;  % FIR滤波器阶数

% 1. Low-Pass (Hamming)
Wn_lp = 100/(fs_A/2);
b1 = fir1(N_order, Wn_lp, 'low', hamming(N_order+1));

% 2. High-Pass (Blackman)
Wn_hp = 300/(fs_A/2);
b2 = fir1(N_order, Wn_hp, 'high', blackman(N_order+1));

% 3. Band-Pass (Freq Samp)
f_bp = [0, 0.25, 0.3, 0.5, 0.55, 1]; 
m_bp = [0, 0,    1,   1,   0,    0]; 
b3 = fir2(N_order, f_bp, m_bp);

% 4. Band-Stop (Kaiser)
Wn_bs = [150 250]/(fs_A/2);
b4 = fir1(N_order, Wn_bs, 'stop', kaiser(N_order+1, 5));


%% --- Figure 1: 滤波器特性 ---
figure('Name', 'Figure 1: FIR 滤波器频率响应特性', 'Color', 'w', 'Position', [50, 50, 1000, 700]);
titles_filt = {'A. Low-Pass (Hamming)', 'B. High-Pass (Blackman)', 'C. Band-Pass (Freq Samp)', 'D. Band-Stop (Kaiser)'};
coeffs_b = {b1, b2, b3, b4};

for i = 1:4
    [H, W] = freqz(coeffs_b{i}, 1, 1024, fs_A);
    
    subplot(4, 2, 2*i-1);
    plot(W, 20*log10(abs(H)), 'LineWidth', 1.5);
    grid on; ylim([-80 5]); xlim([0 fs_A/2]);
    ylabel('Mag (dB)'); title([titles_filt{i} ' - Magnitude']);
    
    subplot(4, 2, 2*i);
    plot(W, unwrap(angle(H))*180/pi, 'r');
    grid on; xlim([0 fs_A/2]);
    ylabel('Phase (deg)'); title('Phase (Linear!)');
end


%% --- Figure 2: 正常信号滤波效果  ---
% 滤波
yA_1 = filter(b1, 1, x_A);
yA_2 = filter(b2, 1, x_A);
yA_3 = filter(b3, 1, x_A);
yA_4 = filter(b4, 1, x_A);

sigs_A = {x_A, yA_1, yA_2, yA_3, yA_4};
names_A = {'Original', 'LP (Keep 50)', 'HP (Keep 400)', 'BP (Keep 200)', 'BS (No 200)'};
cols = {'k', 'b', 'r', 'g', 'm'};

figure('Name', 'Figure 2: 正常信号 - 相干采样频谱 (无泄露)', 'Color', 'w', 'Position', [100, 50, 1000, 800]);

for k = 1:5
    % 左边：时域
    subplot(5, 2, 2*k-1);
    plot(t_A(1:100), sigs_A{k}(1:100), cols{k}, 'LineWidth', 1);
    grid on; axis tight;
    title([names_A{k} ' (Time)']); ylabel('Amp');
    
    % 右边：频域 
    subplot(5, 2, 2*k);
    
    % 1. 设置 N_fft = N_sample (相干采样)
    N_fft = length(sigs_A{k}); 
    
    % 2. 计算真实物理幅度
    % FFT结果幅度是 A*N/2，所以要乘 2/N 还原
    X_k = fft(sigs_A{k}, N_fft);
    Mag = abs(X_k) * 2 / N_sample; 
    
    % 3. 构建频率轴
    f_ax = (0:N_fft-1)*(fs_A/N_fft);
    
    % 4. 使用 stem 画离散图
    stem(f_ax(1:floor(N_fft/2)), Mag(1:floor(N_fft/2)), ...
         cols{k}, 'Marker', '.', 'LineWidth', 1);
    
    grid on; xlim([0 fs_A/2]); ylim([0 1.1]); 
    title('Spectrum (True Amplitude)');
    
    % 标注真实幅度
    if k==1
        text(50, 1.0, '1.0');
        text(200, 0.5, '0.5');
        text(400, 0.3, '0.3');
    end
end


%% --- Figure 3: 混叠信号滤波效果 ---
% 滤波器设计 
b1_B = fir1(N_order, 80/(fs_B/2), 'low', hamming(N_order+1));
b2_B = fir1(N_order, 80/(fs_B/2), 'high', blackman(N_order+1));
f_bp_B = [0, 0.5, 0.6, 0.73, 0.8, 1]; m_bp_B = [0, 0, 1, 1, 0, 0];
b3_B = fir2(N_order, f_bp_B, m_bp_B);
b4_B = fir1(N_order, [90 110]/(fs_B/2), 'stop', kaiser(N_order+1, 5));

yB_1 = filter(b1_B, 1, x_B);
yB_2 = filter(b2_B, 1, x_B);
yB_3 = filter(b3_B, 1, x_B);
yB_4 = filter(b4_B, 1, x_B);

sigs_B = {x_B, yB_1, yB_2, yB_3, yB_4};
names_B = {'Aliased Orig', 'LP (Keep 50)', 'HP (Keep 100)', 'BP (Keep 100)', 'BS (Remove 100)'};

figure('Name', 'Figure 3: 混叠信号 - 相干采样频谱', 'Color', 'w', 'Position', [150, 50, 1000, 800]);

for k = 1:5
    subplot(5, 2, 2*k-1);
    stem(sigs_B{k}(1:50), cols{k}, 'filled', 'MarkerSize', 3);
    grid on; axis tight;
    title([names_B{k} ' (Time)']); ylabel('Amp');
    
    % 右边：频域 
    subplot(5, 2, 2*k);
    
    N_fft = length(sigs_B{k}); % 300点
    X_k = fft(sigs_B{k}, N_fft);
    Mag = abs(X_k) * 2 / N_sample; 
    
    f_ax = (0:N_fft-1)*(fs_B/N_fft);
    
    stem(f_ax(1:floor(N_fft/2)), Mag(1:floor(N_fft/2)), ...
         cols{k}, 'Marker', '.', 'LineWidth', 1);
         
    grid on; xlim([0 fs_B/2]); ylim([0 1.1]);
    title('Spectrum (True Amplitude)');
    
    if k==1
        text(50, 1.0, '1.0');
        text(100, Mag(101), sprintf('%.2f', Mag(101))); 
    end
end
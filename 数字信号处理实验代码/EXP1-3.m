%% ==========================================================
%  数字信号处理实验：信号生成、采样与频谱分析 
% ===========================================================

clear; clc; close all; 

%% --- 第一步：生成模拟信号 x(t) 与 离散序列 ---
% 频率参数：50Hz, 200Hz, 400Hz
f1 = 50;  A1 = 1.0;
f2 = 200; A2 = 0.5;
f3 = 400; A3 = 0.3;

% 50Hz周期=0.02s。N=300点时：
% fs=1000 -> 0.3s (15个周期) 
% fs=300  -> 1.0s (50个周期) 
N_sample = 300; 

% === 模拟连续信号 ===
fs_analog = 10000;         
t_analog = 0:1/fs_analog:0.1; % 画前0.1秒用于展示
x_analog = A1*sin(2*pi*f1*t_analog) + A2*sin(2*pi*f2*t_analog) + A3*sin(2*pi*f3*t_analog);

% === 情况 A: 正常采样 (fs = 1000 Hz) ===
fs_A = 1000;          
t_A = (0:N_sample-1)/fs_A; % 300个点，时长0.3s
x_A = A1*sin(2*pi*f1*t_A) + A2*sin(2*pi*f2*t_A) + A3*sin(2*pi*f3*t_A);

% === 情况 B: 混叠采样 (fs = 300 Hz) ===
fs_B = 300;           
t_B = (0:N_sample-1)/fs_B; % 300个点，时长1.0s
x_B = A1*sin(2*pi*f1*t_B) + A2*sin(2*pi*f2*t_B) + A3*sin(2*pi*f3*t_B);


%% --- 绘图 1：时域采样过程 (x(t) 与 x(n) 叠加) ---
figure('Name', '实验内容1&2：时域采样过程', 'Color', 'w', 'Position', [100, 100, 800, 600]);

% 子图1：正常采样
subplot(2,1,1);
plot(t_analog, x_analog, 'k', 'LineWidth', 1); % 背景连续信号
hold on;
stem(t_A, x_A, 'b', 'filled', 'MarkerSize', 4); % 采样点
hold off;
title(['(a) 满足采样定理 (fs = ' num2str(fs_A) ' Hz): 采样点完美跟踪']);
xlabel('时间 t (s)'); ylabel('幅度'); grid on;
legend('连续信号 x(t)', '采样序列 x(n)');
xlim([0 0.1]); % 限制显示范围，看细节

% 子图2：混叠采样
subplot(2,1,2);
plot(t_analog, x_analog, 'k', 'LineWidth', 1, 'Color', [0.8 0.8 0.8]); 
hold on;
stem(t_B, x_B, 'r', 'filled', 'MarkerSize', 4); 
% 画出混叠后的假信号轨迹 (连接稀疏的采样点)
plot(t_B, x_B, 'r--', 'LineWidth', 1);
hold off;
title(['(b) 发生混叠 (fs = ' num2str(fs_B) ' Hz): 采样点丢失信息']);
xlabel('时间 t (s)'); ylabel('幅度'); grid on;
legend('连续信号 x(t)', '采样序列 x(n)', '混叠假波形');
xlim([0 0.1]); 


%% --- 第三步：FFT 频谱分析 ---
% FFT点数 = 采样点数 (300)，相干采用，不补零
N_fft = 300; 

% === 计算 A 的频谱 ===
X_A_k = fft(x_A, N_fft);
% 幅度计算公式：abs(X) * 2 / N
mag_A = abs(X_A_k) * 2 / N_sample; 
% 频率轴
f_axis_A = (0:N_fft-1) * (fs_A / N_fft); 
% 相位 (只看有幅度的点才有意义，噪声处的相位可忽略)
phase_A = angle(X_A_k) * 180/pi;  

% === 计算 B 的频谱 ===
X_B_k = fft(x_B, N_fft);
mag_B = abs(X_B_k) * 2 / N_sample;
phase_B = angle(X_B_k) * 180/pi;
f_axis_B = (0:N_fft-1) * (fs_B / N_fft);


%% --- 绘图 2：频率响应特性 (离散杆图) ---
figure('Name', '实验内容3：真实幅度频谱分析', 'Color', 'w', 'Position', [150, 100, 1000, 700]);

% === 幅频 A (正常) ===
subplot(2,2,1);
% 画离散谱
stem(f_axis_A(1:N_fft/2), mag_A(1:N_fft/2), 'b', 'Marker', '.', 'LineWidth', 1.5);
xlim([0 fs_A/2]); ylim([0 1.2]);
title(['(a) 幅频特性 (fs=' num2str(fs_A) ') - 真实幅度']);
xlabel('频率 (Hz)'); ylabel('幅度 (V)'); grid on;

% 标注真实值
text(50, 1.0, '1.0');
text(200, 0.5, '0.5');
text(400, 0.3, '0.3');

% === 相频 A (正常) ===
subplot(2,2,2);
plot(f_axis_A(1:N_fft/2), phase_A(1:N_fft/2));
xlim([0 fs_A/2]);
title('(b) 相频特性 (正常)');
xlabel('频率 (Hz)'); ylabel('相位(deg)'); grid on;


% === 幅频 B (混叠) ===
subplot(2,2,3);
stem(f_axis_B(1:N_fft/2), mag_B(1:N_fft/2), 'r', 'Marker', '.', 'LineWidth', 1.5);
xlim([0 fs_B/2]); ylim([0 1.2]);
title(['(c) 幅频特性 (fs=' num2str(fs_B) ') - 混叠']);
xlabel('频率 (Hz)'); ylabel('幅度 (V)'); grid on;

% 标注
text(50, 1.0, '1.0 (50Hz)');
% 混叠处的幅度计算
% 200Hz(0.5) 翻转相位后变成 -0.5
% 400Hz(0.3) 保持相位为 0.3
% 叠加结果 |-0.5 + 0.3| = 0.2
text(100, 0.2, '0.2 (假信号)', 'Color', 'r');

% === 相频 B (混叠) ===
subplot(2,2,4);
plot(f_axis_B(1:N_fft/2), phase_B(1:N_fft/2), 'r');
xlim([0 fs_B/2]);
title('(d) 相频特性 (混叠)');
xlabel('频率 (Hz)'); ylabel('相位(deg)'); grid on;
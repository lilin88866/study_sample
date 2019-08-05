%prach_chain.m

u_list=[129,710,56,783,80,771]
u_list=[129,771]
cv_list=[119,360,500,713];
n_zc=839
head =3000;
n=0:n_zc-1;
tx_time_seq=0;
SNR=10
freq_zc_root=[];
for u = u_list
    zc_root = exp((-1j*pi*u.*n.*(n+1))/n_zc);
    for cv = cv_list
        [zc_seq] = generalzcseq(n,n_zc,cv,zc_root);
        %hold on;
        %figure,plot(zc_seq,"*");
        [rx_freq_zc_seq] = rxfft(zc_seq);
        
        frx_freq_with_cp_gt = mappingtofreq(rx_freq_zc_seq,head,n_zc);
        tx_time_seq = tx_time_seq + ifft(frx_freq_with_cp_gt);
    end
    freq_zc_root=[freq_zc_root; fft(zc_root)];
end

tx_time_seq_with_noise =awgn(tx_time_seq,SNR);
%figure,plot(tx_time_seq_with_noise,".")
cp_length=3168;
rx_freq = fft(tx_time_seq_with_noise);
rx_freq_zc = rx_freq([cp_length+head+1:cp_length+head+839])
%figure,plot(rx_freq,".")
thrsFact=db2pow(15);
close all
for index = 1:2
    corr_zc_seq = freq_zc_root(index,:).* conj(rx_freq_zc)
    corr_zc_seq_1024=[corr_zc_seq zeros(1,1024-839)]
    rx_time = ifft(corr_zc_seq_1024)
    abs_rx_time=abs(rx_time)
    allpower=abs_rx_time.^2
    figure,plot(allpower,"b");
    legend("--power")
    hold on
    
    meanPower=mean(allpower)
    threshold=thrsFact*meanPower;
    y_threshold([1:1024])=threshold;
    plot(y_threshold,"r");
    legend("--threshold")
    noiseMeam=mean(allpower(allpower<threshold));
    noise_length=length(allpower(allpower<threshold))
    ksum2=chi2cdf(0:1:noise_length,2);
    thresFacforCdf_index=find(ksum2>0.9999,1)
    threadhold2=thresFacforCdf_index*noiseMeam
    y_threadhold2([1:1024])=threadhold2;
    plot(y_threadhold2,"m");
    legend("--threadhold2")
    singal=allpower(allpower>threadhold2)
    allpower(find(allpower<threadhold2))=0;
    plot(allpower,"g");
    legend("--singal")
    
    
end

% detect


function [zc_seq] = generalzcseq(n,n_zc,cv,zc_root)
    
    zc_seq = zc_root(mod(cv+n,n_zc)+1);
end

function [rx_freq_zc_seq] = rxfft(zc_seq,zc_root)
    rx_freq_zc_seq = fft(zc_seq);
end

function frx_freq_with_cp_gt = mappingtofreq(rx_freq_zc_seq,head,n_zc)
    cp_length=3168;
    gt_length=2976;
    frx_freq_without_cp_gt = zeros(1,24576);
    frx_freq_without_cp_gt([head+1:head+n_zc]) = rx_freq_zc_seq;
    frx_freq_with_cp_gt=[frx_freq_without_cp_gt([end-cp_length+1:end]) frx_freq_without_cp_gt zeros(1,gt_length)];
end

package steps;

import java.util.HashSet;

public class SequenceIndex {

    /**
     * ایندکس ۱-based می‌گیرد و مقدار آن خانه از دنباله را برمی‌گرداند.
     * مثال: valueAt(81) == 17
     */
    public static long valueAt(long index) {
        if (index < 1) {
            throw new IllegalArgumentException("index must be >= 1");
        }

        // پیدا کردن کوچک‌ترین k که L_k = (k+1) * 2^k >= index
        int k = 0;
        long L = 1; // L_0 = 1

        while (L < index) {
            int nextK = k + 1;
            long pow = 1L << nextK; // 2^nextK

            // nextL = 2 * L + 2^nextK
            // بررسی سرریز
            if (L > (Long.MAX_VALUE - pow) / 2) {
                k = nextK;
                L = Long.MAX_VALUE;
                break;
            }

            L = 2 * L + pow;
            k = nextK;
        }

        long add = 0;

        while (k > 0) {
            // طول S_{k-1} برابر است با k * 2^(k-1)
            long prevLen = ((long) k) * (1L << (k - 1));

            if (index <= prevLen) {
                // داخل بخش اول: S_{k-1}
                k--;
            } else {
                long offset = index - prevLen;

                if (offset <= prevLen) {
                    // داخل بخش دوم: S_{k-1} + 2^(k-1)
                    add += 1L << (k - 1);
                    index = offset;
                    k--;
                } else {
                    // داخل بخش سوم: [1, 2, ..., 2^k]
                    return add + (offset - prevLen);
                }
            }
        }

        // رسیدیم به S_0 = [1]
        return add + 1;
    }

    public static void main(String[] args) {

        HashSet<Long> set=new HashSet<>();
        HashSet<Long> set1=new HashSet<>();
        HashSet<Long> set2=new HashSet<>();
        HashSet<Long> set3=new HashSet<>();
        HashSet<Long> set4=new HashSet<>();
        HashSet<Long> set5=new HashSet<>();
        HashSet<Long> set6=new HashSet<>();
        HashSet<Long> set7=new HashSet<>();
        HashSet<Long> set8=new HashSet<>();
        HashSet<Long> set9=new HashSet<>();
        HashSet<Long> set10=new HashSet<>();
        HashSet<Long> set11=new HashSet<>();
        for (int i = 1; i < 10000; i++) {

           long val= valueAt(i);
           String newS="";
           String newOne="";
            if(set.add(val)){
                newS=" # ";
            }else{
                newS="";
                if(set1.add(val)){
                    newS=" ## ";
                }else{

                    if(set2.add(val)){
                        newS=" ### ";
                    }else{

                        if(set3.add(val)){
                            newS=" #### ";
                        }else{
                            if(set4.add(val)){
                                newS=" ##### ";
                            } else {
                                if(set5.add(val)){
                                    newS=" ###### ";
                                }else {
                                    if(set6.add(val)){
                                        newS=" ## #### ";
                                    }else{
                                        if(set7.add(val)){
                                            newS=" ### ####";
                                        } else{
                                            if(set8.add(val)){
                                                newS=" #### #### ";
                                            } else{
                                                if(set9.add(val)){
                                                    newS=" #### ##### # ";
                                                } else{
                                                    if(set10.add(val)){
                                                        newS=" #### ####  ##";
                                                    } else{
                                                        if(set11.add(val)){
                                                            newS=" #### ####  ###";
                                                        } else{
                                                            newS=" #### ####  ####";
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            if(val==1) newOne=" * "; else newOne="   ";
            System.out.println(newOne+i+  " :  "+val+newS );

        }
    }
}
package com.youlai.boot.moudle.syn.jsd.api.param.response;

import com.google.gson.annotations.SerializedName;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@NoArgsConstructor
@Data
public class StudentResp {

    @SerializedName("Total")
    private Integer total;
    @SerializedName("Rows")
    private List<RowsDTO> rows;

    @NoArgsConstructor
    @Data
    public static class RowsDTO {
        @SerializedName("ll")
        private String ll;
        @SerializedName("zhqsjdh")
        private String zhqsjdh;
        @SerializedName("csrq")
        private String csrq;
        @SerializedName("sfzjh")
        private String sfzjh;
        @SerializedName("lxqx")
        private String lxqx;
        @SerializedName("qzlxdm")
        private String qzlxdm;
        @SerializedName("wlkh")
        private String wlkh;
        @SerializedName("dh")
        private String dh;
        @SerializedName("xsdqztdm")
        private String xsdqztdm;
        @SerializedName("mydm")
        private String mydm;
        @SerializedName("xmpy")
        private String xmpy;
        @SerializedName("zbdm")
        private String zbdm;
        @SerializedName("lhrq")
        private String lhrq;
        @SerializedName("lxslbdm")
        private String lxslbdm;
        @SerializedName("zhxldm")
        private String zhxldm;
        @SerializedName("sjpwh")
        private String sjpwh;
        @SerializedName("hynldm")
        private String hynldm;
        @SerializedName("zcrq")
        private String zcrq;
        @SerializedName("sqbh")
        private String sqbh;
        @SerializedName("pqgjdqdm")
        private String pqgjdqdm;
        @SerializedName("czdh")
        private String czdh;
        @SerializedName("hzm")
        private String hzm;
        @SerializedName("xyzjdm")
        private String xyzjdm;
        @SerializedName("lxyy")
        private String lxyy;
        @SerializedName("qfrq")
        private String qfrq;
        @SerializedName("zhswdbrdh")
        private String zhswdbrdh;
        @SerializedName("hzx")
        private String hzx;
        @SerializedName("sqrq")
        private String sqrq;
        @SerializedName("ywxm")
        private String ywxm;
        @SerializedName("txdz")
        private String txdz;
        @SerializedName("dke_op_type")
        private String dkeOpType;
        @SerializedName("zdxslbdm")
        private String zdxslbdm;
        @SerializedName("yynldm")
        private String yynldm;
        @SerializedName("zydm")
        private String zydm;
        @SerializedName("lqlbdm")
        private String lqlbdm;
        @SerializedName("pzlxqx")
        private String pzlxqx;
        @SerializedName("xxksrq")
        private String xxksrq;
        @SerializedName("qtyy")
        private String qtyy;
        @SerializedName("lqrq")
        private String lqrq;
        @SerializedName("cym")
        private String cym;
        @SerializedName("dzxx")
        private String dzxx;
        @SerializedName("zjh")
        private String zjh;
        @SerializedName("tjdwdh")
        private String tjdwdh;
        @SerializedName("ygzxxdw")
        private String ygzxxdw;
        @SerializedName("jtzz")
        private String jtzz;
        @SerializedName("ykth")
        private String ykth;
        @SerializedName("tjdw")
        private String tjdw;
        @SerializedName("zwhybxxx")
        private String zwhybxxx;
        @SerializedName("jlzh")
        private String jlzh;
        @SerializedName("sfzjlxdm")
        private String sfzjlxdm;
        @SerializedName("fylydm")
        private String fylydm;
        @SerializedName("jbyrq")
        private String jbyrq;
        @SerializedName("jkzkdm")
        private String jkzkdm;
        @SerializedName("type")
        private String type;
        @SerializedName("ywhybxxx")
        private String ywhybxxx;
        @SerializedName("bh")
        private String bh;
        @SerializedName("dke_op_ts")
        private String dkeOpTs;
        @SerializedName("xbdm")
        private String xbdm;
        @SerializedName("lkrq")
        private String lkrq;
        @SerializedName("yxmc")
        private String yxmc;
        @SerializedName("yxdm")
        private String yxdm;
        @SerializedName("cscbh")
        private String cscbh;
        @SerializedName("hyzkdm")
        private String hyzkdm;
        @SerializedName("skyydm")
        private String skyydm;
        @SerializedName("bz")
        private String bz;
        @SerializedName("xxjsrq")
        private String xxjsrq;
        @SerializedName("qfdw")
        private String qfdw;
        @SerializedName("zhswdbr")
        private String zhswdbr;
        @SerializedName("qzh")
        private String qzh;
        @SerializedName("bxhyjsrq")
        private String bxhyjsrq;
        @SerializedName("qfdd")
        private String qfdd;
        @SerializedName("sfzx")
        private String sfzx;
        @SerializedName("sfzjyxq")
        private String sfzjyxq;
        @SerializedName("csgdqdm")
        private String csgdqdm;
        @SerializedName("xh")
        private String xh;
        @SerializedName("sfhzy")
        private String sfhzy;
        @SerializedName("gjdqdm")
        private String gjdqdm;
        @SerializedName("tlqxdm")
        private String tlqxdm;
        @SerializedName("pzjg")
        private String pzjg;
        @SerializedName("dwdm")
        private String dwdm;
        @SerializedName("xm")
        private String xm;
        @SerializedName("csd")
        private String csd;
        @SerializedName("yddh")
        private String yddh;
        @SerializedName("lxrq")
        private String lxrq;
        @SerializedName("yzy")
        private String yzy;
        @SerializedName("xzzz")
        private String xzzz;
        @SerializedName("bmh")
        private String bmh;
        @SerializedName("bxhyksrq")
        private String bxhyksrq;
        @SerializedName("jtdh")
        private String jtdh;
    }
}

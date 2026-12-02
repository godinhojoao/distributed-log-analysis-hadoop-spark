import java.io.IOException;
import org.apache.hadoop.conf.Configuration;
import org.apache.hadoop.fs.Path;
import org.apache.hadoop.io.LongWritable;
import org.apache.hadoop.io.Text;
import org.apache.hadoop.mapreduce.*;
import org.apache.hadoop.mapreduce.lib.input.FileInputFormat;
import org.apache.hadoop.mapreduce.lib.output.FileOutputFormat;
import org.apache.hadoop.util.GenericOptionsParser;

// Q2 - accesses per IP. Map: (ip, 1). Reduce: sum.
// The reducer is also the combiner: sum is associative and commutative.
public class Q2 {
    public static class IpMapper extends Mapper<LongWritable, Text, Text, LongWritable> {
        private static final LongWritable ONE = new LongWritable(1);
        private final Text ip = new Text();

        protected void map(LongWritable k, Text line, Context ctx) throws IOException, InterruptedException {
            String s = line.toString();
            if (s.isEmpty() || s.startsWith("timestamp")) return; // skip header
            ip.set(s.split(",")[1]); // timestamp,ip,recurso,status,bytes
            ctx.write(ip, ONE);
        }
    }

    public static class Sum extends Reducer<Text, LongWritable, Text, LongWritable> {
        protected void reduce(Text k, Iterable<LongWritable> vs, Context ctx) throws IOException, InterruptedException {
            long n = 0;
            for (LongWritable v : vs) n += v.get();
            ctx.write(k, new LongWritable(n));
        }
    }

    public static void main(String[] args) throws Exception {
        Configuration conf = new Configuration();
        String[] a = new GenericOptionsParser(conf, args).getRemainingArgs(); // accepts -D options
        conf.set("mapreduce.output.textoutputformat.separator", ",");
        Job job = Job.getInstance(conf, "Q2");
        job.setJarByClass(Q2.class);
        job.setMapperClass(IpMapper.class);
        job.setCombinerClass(Sum.class);
        job.setReducerClass(Sum.class);
        job.setOutputKeyClass(Text.class);
        job.setOutputValueClass(LongWritable.class);
        FileInputFormat.addInputPath(job, new Path(a[0]));
        FileOutputFormat.setOutputPath(job, new Path(a[1]));
        System.exit(job.waitForCompletion(true) ? 0 : 1);
    }
}

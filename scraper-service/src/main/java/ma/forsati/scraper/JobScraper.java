package ma.forsati.scraper;

import java.util.*;
import ma.forsati.contracts.JobInput;

public interface JobScraper {
  String sourceId();

  List<JobInput> collect(SafeHttp http, SourceAuthorizationPolicy policy, int maxPages)
      throws Exception;
}
